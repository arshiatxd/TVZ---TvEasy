'use strict';

const { contextBridge, ipcRenderer } = require('electron');

contextBridge.exposeInMainWorld('tveasy', {
  windowControl: (action) => ipcRenderer.invoke('window:control', action),
  bootstrap: () => ipcRenderer.invoke('app:bootstrap'),
  updateSettings: (patch) => ipcRenderer.invoke('settings:update', patch),

  listChannels: (params) => ipcRenderer.invoke('channels:list', params),
  setEnabledCountries: (codes) => ipcRenderer.invoke('countries:setEnabled', codes),
  syncCountry: (code) => ipcRenderer.invoke('channels:sync', code),
  syncKidsChannels: () => ipcRenderer.invoke('channels:syncKids'),
  addCustomChannel: (payload) => ipcRenderer.invoke('channels:addCustom', payload),
  deleteCustomChannel: (id) => ipcRenderer.invoke('channels:deleteCustom', id),
  toggleFavorite: (id) => ipcRenderer.invoke('channels:toggleFavorite', id),
  recordWatch: (id) => ipcRenderer.invoke('channels:recordWatch', id),
  saveWorkingServer: (channelId, serverIndex) => ipcRenderer.invoke('channels:saveWorkingServer', { channelId, serverIndex }),

  addPlaylist: (name, url) => ipcRenderer.invoke('playlists:add', { name, url }),
  resolveGithubPlaylist: (url) => ipcRenderer.invoke('playlists:resolveGithub', url),
  importPlaylistFile: () => ipcRenderer.invoke('playlists:importFile'),
  deletePlaylist: (id) => ipcRenderer.invoke('playlists:delete', id),
  openLocalVideo: () => ipcRenderer.invoke('media:openLocalFile'),
  addBookmark: (name, url) => ipcRenderer.invoke('bookmarks:add', { name, url }),
  deleteBookmark: (id) => ipcRenderer.invoke('bookmarks:delete', id),

  setStreamHeaders: (payload) => ipcRenderer.invoke('player:setStreamHeaders', payload),
  resetPortalBlocked: () => ipcRenderer.invoke('portal:resetBlocked'),
  resolveStreamSilent: (payload) => ipcRenderer.invoke('portal:resolveStreamSilent', payload),
  cancelResolveSilent: () => ipcRenderer.invoke('portal:cancelResolveSilent'),
  discoverServers: (payload) => ipcRenderer.invoke('channels:discoverServers', payload),
  cancelDiscoverServers: () => ipcRenderer.invoke('channels:cancelDiscover'),

  fetchPpvEvents: (opts) => ipcRenderer.invoke('ppv:fetch', opts),
  fetchSportsSchedule: (opts) => ipcRenderer.invoke('sports:schedule', opts),
  fetchIranLiveSports: (opts) => ipcRenderer.invoke('sports:iranLive', opts),
  fetchKitsuAnime: (params) => ipcRenderer.invoke('anime:kitsu', params),
  fetchSweetFoxCatalog: (params) => ipcRenderer.invoke('sweetfox:catalog', params),
  searchSweetFox: (payload) => ipcRenderer.invoke('sweetfox:search', payload),
  fetchSweetFoxSeasons: (tmdbId) => ipcRenderer.invoke('sweetfox:seasons', tmdbId),
  buildSweetFoxServers: (payload) => ipcRenderer.invoke('sweetfox:servers', payload),

  fetchMoviesCatalog: (params) => ipcRenderer.invoke('movies:catalog', params),
  fetchMoviesShowcase: (opts) => ipcRenderer.invoke('movies:showcase', opts),
  fetchCartoonsShowcase: (opts) => ipcRenderer.invoke('cartoons:showcase', opts),
  searchMoviesCombined: (payload) => ipcRenderer.invoke('movies:search', payload),
  fetchMovieLandMovieStream: (uid) => ipcRenderer.invoke('movieland:movieStream', uid),
  fetchMovieLandSeriesSeasons: (slug) => ipcRenderer.invoke('movieland:seriesSeasons', slug),
  fetchMovieLandEpisodeStream: (uid) => ipcRenderer.invoke('movieland:episodeStream', uid),
  findMovieLandMatch: (payload) => ipcRenderer.invoke('movieland:findMatch', payload),

  listDownloads: () => ipcRenderer.invoke('downloads:list'),
  startDownload: (req) => ipcRenderer.invoke('downloads:start', req),
  cancelDownload: (id) => ipcRenderer.invoke('downloads:cancel', id),
  removeDownload: (id, deleteFile = true) => ipcRenderer.invoke('downloads:remove', { id, deleteFile }),
  showDownloadInFolder: (filePath) => ipcRenderer.invoke('downloads:showInFolder', filePath),
  openDownloadsDir: () => ipcRenderer.invoke('downloads:openDir'),
  chooseDownloadsFolder: () => ipcRenderer.invoke('downloads:chooseFolder'),
  detectDownloadManagers: () => ipcRenderer.invoke('downloads:detectManagers'),
  sendToDownloadManager: (payload) => ipcRenderer.invoke('downloads:sendToManager', payload),

  copyText: (text) => ipcRenderer.invoke('clipboard:write', text),
  openExternal: (url) => ipcRenderer.invoke('shell:openExternal', url),
  checkUpdate: () => ipcRenderer.invoke('update:check'),

  onDownloadsUpdated: (cb) => ipcRenderer.on('downloads:updated', (_e, data) => cb(data)),
  onPortalStreamDetected: (cb) => ipcRenderer.on('portal:stream-detected', (_e, data) => cb(data)),
  onPortalBlockedCount: (cb) => ipcRenderer.on('portal:blocked-count', (_e, count) => cb(count)),
  onDiscoverProgress: (cb) => ipcRenderer.on('channels:discoverProgress', (_e, data) => cb(data)),
  onSilentResolveProgress: (cb) => ipcRenderer.on('portal:resolveProgress', (_e, data) => cb(data))
});
