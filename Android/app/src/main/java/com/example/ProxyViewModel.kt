package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicInteger

class ProxyViewModel(
    private val repository: ProxyRepository,
    val dataStoreManager: DataStoreManager,
    private val bannerRepository: BannerRepository = BannerRepository()
) : ViewModel() {

    private val _bannerItems = MutableStateFlow<List<BannerItem>>(emptyList()); val bannerItems = _bannerItems.asStateFlow()
    private val _uiState = MutableStateFlow<UiState>(UiState.Loading); val uiState = _uiState.asStateFlow()
    private val _isRefreshing = MutableStateFlow(false); val isRefreshing = _isRefreshing.asStateFlow()
    private val _isScanning = MutableStateFlow(false); val isScanning = _isScanning.asStateFlow()
    private val _isOfflineNoticeVisible = MutableStateFlow(false); val isOfflineNoticeVisible = _isOfflineNoticeVisible.asStateFlow()
    private val _quickSwitchIdx = MutableStateFlow(0)

    val selectedLanguage = dataStoreManager.selectedLanguageFlow.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val themeMode = dataStoreManager.themeModeFlow.stateIn(viewModelScope, SharingStarted.Eagerly, "dark")
    val cosmicAccent = dataStoreManager.cosmicAccentFlow.stateIn(viewModelScope, SharingStarted.Eagerly, "cyan")
    val galaxyBgEnabled = dataStoreManager.galaxyBgEnabledFlow.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val compactMode = dataStoreManager.compactModeFlow.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val turboScan = dataStoreManager.turboScanFlow.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val autoScanEnabled = dataStoreManager.autoScanEnabledFlow.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val autoScanInterval = dataStoreManager.autoScanIntervalFlow.stateIn(viewModelScope, SharingStarted.Eagerly, 20)
    val bannerSliderEnabled = dataStoreManager.bannerSliderEnabledFlow.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val savedLinks = dataStoreManager.favoritesFlow.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    private val _allProxiesList = MutableStateFlow<List<ProxyItem>>(emptyList())

    val savedProxies: StateFlow<List<ProxyItem>> = combine(_allProxiesList, savedLinks) { all, favs ->
        val ex = all.filter { favs.contains(it.link) }
        val miss = favs - ex.map { it.link }.toSet()
        (if (miss.isEmpty()) ex else ex + ProxyParser.parse(miss.joinToString("\n"))).map { it.copy(isFavorite = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fastestProxy: StateFlow<ProxyItem?> = _allProxiesList.map { list ->
        list.filter { it.isAlive && it.ping > 0 }.minByOrNull { it.ping }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val displayProxies: StateFlow<List<ProxyItem>> = combine(_allProxiesList, _isOfflineNoticeVisible) { proxies, offline ->
        val hasAlive = proxies.any { it.isAlive }
        val allSc = proxies.isNotEmpty() && proxies.all { it.isScanned }
        val filtered = when {
            offline -> proxies
            allSc && !hasAlive -> proxies
            else -> proxies.filter { !it.isScanned || (it.isAlive && it.ping in 1..1200L) }
                .let { if (it.isEmpty() && proxies.isNotEmpty() && !allSc) proxies else it }
        }
        filtered
            .sortedWith(compareBy<ProxyItem> { !it.isAlive }.thenBy { if (it.isAlive) it.ping else it.id.toLong() })
            .distinctBy { it.subnet24 }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun nextQuickSwitchProxy(): ProxyItem? {
        val alive = displayProxies.value.filter { it.isAlive && it.ping > 0 }
        if (alive.isEmpty()) return null
        val nxt = (_quickSwitchIdx.value + 1) % alive.size
        _quickSwitchIdx.value = nxt
        return alive[nxt]
    }

    private var scanningJob: Job? = null
    private var autoScanJob: Job? = null

    private fun startLiveScan(proxies: List<ProxyItem>) {
        scanningJob?.cancel()
        scanningJob = viewModelScope.launch(Dispatchers.Default) {
            _isScanning.value = true
            _quickSwitchIdx.value = 0
            val useTurbo = turboScan.value
            // Deduplicate subnets BEFORE pinging & cap to 60 -> 2x faster, half the CPU/battery!
            val trimmed = proxies.distinctBy { it.subnet24 }.take(60)
                .mapIndexed { i, p -> p.copy(id = i + 1, isScanned = false, ping = -1, isAlive = false) }
            _allProxiesList.value = trimmed
            _uiState.value = UiState.Success(trimmed)

            val latest = trimmed.toMutableList()
            val sem = kotlinx.coroutines.sync.Semaphore(14)
            val fastFound = AtomicInteger(0)
            var lastEmit = 0L

            val jobs = trimmed.mapIndexed { idx, p ->
                launch {
                    if (useTurbo && fastFound.get() >= 8) {
                        synchronized(latest) { latest[idx] = p.copy(isScanned = true, isAlive = false) }
                        return@launch
                    }
                    sem.acquire()
                    try {
                        if (useTurbo && fastFound.get() >= 8) {
                            synchronized(latest) { latest[idx] = p.copy(isScanned = true, isAlive = false) }
                            return@launch
                        }
                        val ms = PingService.ping(p.server, p.port, timeoutMs = 1800)
                        val upd = if (ms > 0) p.copy(ping = ms, isAlive = true, isScanned = true)
                                  else p.copy(ping = -1, isAlive = false, isScanned = true)
                        if (upd.isAlive && upd.ping < 150) fastFound.incrementAndGet()
                        val now = System.currentTimeMillis()
                        synchronized(latest) {
                            latest[idx] = upd
                            // Throttle UI state emission to every ~180ms so Compose never lags!
                            if (now - lastEmit >= 180L) {
                                lastEmit = now
                                _allProxiesList.value = latest.toList()
                            }
                        }
                    } finally { sem.release() }
                }
            }
            jobs.forEach { it.join() }
            _allProxiesList.value = latest.toList()
            _isScanning.value = false
        }
    }

    init {
        fetchBannerImages()
        viewModelScope.launch {
            dataStoreManager.getCachedProxies()?.let { raw ->
                val list = ProxyParser.parse(raw)
                if (list.isNotEmpty() && _allProxiesList.value.isEmpty()) {
                    _allProxiesList.value = list
                    _uiState.value = UiState.Success(list)
                }
            }
        }
        fetchAndScanProxies()
        viewModelScope.launch {
            combine(autoScanEnabled, autoScanInterval) { e, i -> e to i }.collectLatest { (e, i) ->
                if (e) startAutoScanProgress(i) else stopAutoScanProgress()
            }
        }
    }

    fun fetchBannerImages() {
        viewModelScope.launch {
            dataStoreManager.getCachedBanners()?.takeIf { it.isNotBlank() && _bannerItems.value.isEmpty() }?.let { j ->
                parseBannersJson(j).takeIf { it.isNotEmpty() }?.let { _bannerItems.value = it }
            }
            try {
                val items = bannerRepository.fetchBannerItems()
                if (items.isNotEmpty()) {
                    _bannerItems.value = items
                    dataStoreManager.saveCachedBanners(serializeBannersJson(items))
                }
            } catch (_: Exception) {}
        }
    }

    private fun serializeBannersJson(items: List<BannerItem>) = JSONArray().apply {
        items.forEach { put(JSONObject().put("imageUrl", it.imageUrl).put("targetLink", it.targetLink ?: "")) }
    }.toString()

    private fun parseBannersJson(json: String) = try {
        val a = JSONArray(json)
        List(a.length()) { val o = a.getJSONObject(it); BannerItem(o.getString("imageUrl"), o.optString("targetLink").takeIf { s -> s.isNotBlank() }) }
    } catch (_: Exception) { emptyList() }

    fun fetchAndScanProxies() {
        viewModelScope.launch {
            if (_allProxiesList.value.isEmpty()) _uiState.value = UiState.Loading
            try {
                val raw = repository.fetchProxiesRaw()
                val list = ProxyParser.parse(raw)
                if (list.isNotEmpty()) {
                    _isOfflineNoticeVisible.value = false
                    dataStoreManager.saveCachedProxies(raw)
                    startLiveScan(list)
                } else handleFetchFailure(Exception("Empty proxy list"))
            } catch (e: Exception) { handleFetchFailure(e) }
        }
    }

    private suspend fun handleFetchFailure(e: Exception) {
        val cached = dataStoreManager.getCachedProxies()?.let { ProxyParser.parse(it) }.orEmpty()
        if (cached.isNotEmpty()) { _isOfflineNoticeVisible.value = true; startLiveScan(cached); return }
        if (_allProxiesList.value.isNotEmpty()) { _isOfflineNoticeVisible.value = true; _uiState.value = UiState.Success(_allProxiesList.value) }
        else _uiState.value = UiState.Error(e.localizedMessage ?: "Failed to load proxies")
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val raw = repository.fetchProxiesRaw()
                val list = ProxyParser.parse(raw)
                if (list.isNotEmpty()) {
                    _isOfflineNoticeVisible.value = false
                    dataStoreManager.saveCachedProxies(raw)
                    startLiveScan(list)
                } else handleFetchFailure(Exception("Empty proxy list"))
            } catch (e: Exception) { handleFetchFailure(e) } finally { _isRefreshing.value = false }
        }
    }

    fun toggleSave(link: String) { viewModelScope.launch { dataStoreManager.toggleFavorite(link) } }
    fun setLanguage(v: String) { viewModelScope.launch { dataStoreManager.saveSelectedLanguage(v) } }
    fun setThemeMode(v: String) { viewModelScope.launch { dataStoreManager.saveThemeMode(v) } }
    fun setCosmicAccent(v: String) { viewModelScope.launch { dataStoreManager.saveCosmicAccent(v) } }
    fun setGalaxyBgEnabled(v: Boolean) { viewModelScope.launch { dataStoreManager.saveGalaxyBgEnabled(v) } }
    fun setCompactMode(v: Boolean) { viewModelScope.launch { dataStoreManager.saveCompactMode(v) } }
    fun setTurboScan(v: Boolean) { viewModelScope.launch { dataStoreManager.saveTurboScan(v) } }
    fun setBannerSliderEnabled(v: Boolean) { viewModelScope.launch { dataStoreManager.saveBannerSliderEnabled(v) } }
    fun setAutoScanEnabled(v: Boolean) { viewModelScope.launch { dataStoreManager.saveAutoScanEnabled(v) } }
    fun setAutoScanInterval(v: Int) { viewModelScope.launch { dataStoreManager.saveAutoScanInterval(v) } }

    private fun startAutoScanProgress(sec: Int) {
        autoScanJob?.cancel()
        autoScanJob = viewModelScope.launch {
            while (true) {
                delay(sec * 1000L)
                try {
                    val raw = repository.fetchProxiesRaw()
                    val list = ProxyParser.parse(raw)
                    if (list.isNotEmpty()) {
                        _isOfflineNoticeVisible.value = false
                        dataStoreManager.saveCachedProxies(raw)
                        startLiveScan(list)
                    }
                } catch (_: Exception) {}
            }
        }
    }
    private fun stopAutoScanProgress() { autoScanJob?.cancel(); autoScanJob = null }
    override fun onCleared() { super.onCleared(); stopAutoScanProgress(); scanningJob?.cancel() }
}
