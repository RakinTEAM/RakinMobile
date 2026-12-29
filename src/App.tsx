import {useEffect, useMemo, useState} from 'react';
import {AlertCircle, Check, Download, FolderOpen, Moon, Sun} from 'lucide-react';
import BuildGuide from './components/BuildGuide.tsx';
import SourceExplorer from './components/SourceExplorer.tsx';
import type {ActiveTab, ProjectManifest} from './types.ts';
import {formatBytes} from './types.ts';

const REQUIRED_MODULES = [
  {section: 'Home Dashboard', file: 'app/src/main/java/com/rakin/rakinmobile/ui/screens/HomeScreen.kt', summary: 'Live clock & date, search bar, pinned app dock, real app launcher'},
  {section: 'Themes', file: 'app/src/main/java/com/rakin/rakinmobile/ui/screens/ThemesScreen.kt', summary: 'System/Light/Dark modes, 5 Material 3 palettes, Dynamic Color, icon shapes'},
  {section: 'Wallpapers', file: 'app/src/main/java/com/rakin/rakinmobile/ui/screens/WallpapersScreen.kt', summary: '6 built-in custom wallpapers, dim slider, gallery image picker'},
  {section: 'Notifications', file: 'app/src/main/java/com/rakin/rakinmobile/ui/screens/NotificationsScreen.kt', summary: 'Android 13+ permission request, test alert sender, local history'},
  {section: 'Profile', file: 'app/src/main/java/com/rakin/rakinmobile/ui/screens/ProfileScreen.kt', summary: 'Local editable RAKIN profile with auto-detected phone info'},
  {section: 'File Information', file: 'app/src/main/java/com/rakin/rakinmobile/ui/screens/FilesScreen.kt', summary: 'StatFs storage, RAM, APK & cache sizes, safe cache cleaner'},
  {section: 'Settings', file: 'app/src/main/java/com/rakin/rakinmobile/ui/screens/SettingsScreen.kt', summary: 'Display, dark mode, colors, wallpaper, language, notifications, version'},
  {section: 'About RAKINMOBILE', file: 'app/src/main/java/com/rakin/rakinmobile/ui/screens/AboutScreen.kt', summary: 'RAKIN branding, ColorOS notes, shareable device report'},
];

export default function App() {
  const [manifest, setManifest] = useState<ProjectManifest | null>(null);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [activeTab, setActiveTab] = useState<ActiveTab>('overview');
  const [jumpFilePath, setJumpFilePath] = useState<string | null>(null);
  const [downloading, setDownloading] = useState(false);
  const [isDark, setIsDark] = useState<boolean>(() => {
    if (typeof window === 'undefined') return false;
    return window.matchMedia('(prefers-color-scheme: dark)').matches;
  });

  useEffect(() => {
    document.documentElement.classList.toggle('dark', isDark);
  }, [isDark]);

  useEffect(() => {
    fetch('/api/project-files')
      .then(async (res) => {
        if (!res.ok) throw new Error('Could not load Android project inventory.');
        return (await res.json()) as ProjectManifest;
      })
      .then((data) => setManifest(data))
      .catch((err) => setLoadError(err instanceof Error ? err.message : 'Failed to load project files.'))
      .finally(() => setLoading(false));
  }, []);

  const filePathSet = useMemo(() => {
    return new Set(manifest?.files.map((f) => f.path) || []);
  }, [manifest]);

  const kotlinCount = useMemo(
    () => manifest?.files.filter((f) => f.path.endsWith('.kt')).length ?? 0,
    [manifest]
  );

  const iconCount = useMemo(
    () => manifest?.files.filter((f) => f.category === 'Icons & Drawables').length ?? 0,
    [manifest]
  );

  const handleDownloadZip = async () => {
    if (downloading) return;
    setDownloading(true);
    try {
      const res = await fetch('/api/download-zip');
      if (!res.ok) throw new Error('ZIP export failed');
      const blob = await res.blob();
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'RAKINMOBILE-android-project.zip';
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
    } catch {
      setLoadError('Could not download the project ZIP archive.');
    } finally {
      setDownloading(false);
    }
  };

  const inspectFile = (filePath: string) => {
    setJumpFilePath(filePath);
    setActiveTab('source');
  };

  return (
    <div className="min-h-screen bg-[#F6F7F8] dark:bg-[#0B0F13] text-slate-900 dark:text-slate-100">
      {/* Strict 3-zone top bar contract */}
      <header className="sticky top-0 z-20 border-b border-slate-200 dark:border-slate-800 bg-white/95 dark:bg-[#10151B]/95 backdrop-blur-sm">
        <div className="mx-auto flex max-w-6xl items-center justify-between gap-8 px-6 py-3.5">
          <a
            href="#overview"
            onClick={(e) => {
              e.preventDefault();
              setActiveTab('overview');
            }}
            className="text-lg font-bold tracking-tight text-slate-900 dark:text-white whitespace-nowrap shrink-0"
          >
            RAKINMOBILE
          </a>

          <nav className="hidden md:flex items-center gap-6 text-sm font-medium">
            {(
              [
                ['overview', 'Overview'],
                ['source', 'Source Files'],
                ['build', 'Build APK'],
                ['oppo', 'OPPO Install'],
              ] as Array<[ActiveTab, string]>
            ).map(([tab, label]) => (
              <button
                key={tab}
                type="button"
                onClick={() => setActiveTab(tab)}
                className={`whitespace-nowrap shrink-0 transition-colors cursor-pointer pb-0.5 ${
                  activeTab === tab
                    ? 'text-[#0A6847] dark:text-[#34D399] border-b-2 border-[#0A6847] dark:border-[#34D399]'
                    : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white'
                }`}
              >
                {label}
              </button>
            ))}
          </nav>

          <div className="flex items-center gap-3 shrink-0">
            <button
              type="button"
              onClick={handleDownloadZip}
              disabled={downloading}
              className="inline-flex items-center gap-2 rounded-lg bg-[#0A6847] px-4 py-2 text-xs font-semibold text-white hover:bg-[#08553a] disabled:opacity-60 transition-colors cursor-pointer whitespace-nowrap shrink-0"
            >
              <Download className="h-3.5 w-3.5" />
              {downloading ? 'Packaging...' : 'Download ZIP'}
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-6 py-8 md:py-10 space-y-8">
        {/* Mobile tabs + theme switch toolbar (below header to preserve clean 3-zone top bar) */}
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex md:hidden items-center gap-1 rounded-lg bg-slate-200/70 dark:bg-slate-800/80 p-1 overflow-x-auto">
            {(
              [
                ['overview', 'Overview'],
                ['source', 'Source'],
                ['build', 'Build'],
                ['oppo', 'OPPO'],
              ] as Array<[ActiveTab, string]>
            ).map(([tab, label]) => (
              <button
                key={tab}
                type="button"
                onClick={() => setActiveTab(tab)}
                className={`whitespace-nowrap shrink-0 rounded-md px-3 py-1.5 text-xs font-medium cursor-pointer ${
                  activeTab === tab
                    ? 'bg-white dark:bg-[#13181D] text-slate-900 dark:text-white shadow-sm'
                    : 'text-slate-600 dark:text-slate-400'
                }`}
              >
                {label}
              </button>
            ))}
          </div>

          <div className="text-xs text-slate-500 dark:text-slate-400">
            <span>com.rakin.rakinmobile</span>
            <span aria-hidden="true" className="mx-2">·</span>
            <span>Kotlin &amp; Jetpack Compose</span>
            <span aria-hidden="true" className="mx-2">·</span>
            <span>Made by RAKIN</span>
          </div>

          <button
            type="button"
            onClick={() => setIsDark((prev) => !prev)}
            aria-label={isDark ? 'Switch to light theme' : 'Switch to dark theme'}
            className="inline-flex items-center gap-1.5 rounded-lg border border-slate-200 dark:border-slate-800 bg-white dark:bg-[#13181D] px-3 py-1.5 text-xs font-medium text-slate-700 dark:text-slate-300 hover:bg-slate-50 dark:hover:bg-slate-800 transition-colors cursor-pointer whitespace-nowrap shrink-0"
          >
            {isDark ? <Sun className="h-3.5 w-3.5" /> : <Moon className="h-3.5 w-3.5" />}
            {isDark ? 'Light' : 'Dark'}
          </button>
        </div>

        {/* Honest build environment notice */}
        <div className="rounded-xl border border-amber-300/70 dark:border-amber-800/70 bg-amber-50/70 dark:bg-amber-950/30 p-4 flex items-start gap-3">
          <AlertCircle className="mt-0.5 h-5 w-5 text-amber-700 dark:text-amber-400 shrink-0" />
          <div className="text-sm leading-relaxed text-amber-950 dark:text-amber-100">
            <strong className="font-semibold">APK not compiled in this browser environment:</strong>{' '}
            This cloud web container does not have Java, Gradle, or the Android SDK installed, so no APK file has been generated here. All native Kotlin, Jetpack Compose, Gradle, manifest, resource, and icon files are ready in <code className="font-mono">/android</code>. Download the project ZIP to compile the real APK in Android Studio or via the included GitHub Actions workflow.
          </div>
        </div>

        {loadError && (
          <div className="rounded-xl border border-red-200 dark:border-red-900 bg-red-50 dark:bg-red-950/40 p-4 text-sm text-red-700 dark:text-red-300">
            {loadError}
          </div>
        )}

        {activeTab === 'overview' && (
          <div className="space-y-8">
            {/* Hero summary */}
            <section className="grid grid-cols-1 lg:grid-cols-[minmax(0,1fr)_320px] gap-6 items-stretch">
              <div className="rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-[#13181D] p-7 flex flex-col justify-between gap-6">
                <div>
                  <h1 className="text-3xl md:text-4xl font-bold tracking-tight text-slate-900 dark:text-white [text-wrap:balance]">
                    Native Android Studio Project Package
                  </h1>
                  <p className="mt-3 max-w-2xl text-base leading-relaxed text-slate-600 dark:text-slate-400">
                    This is the real Kotlin and Jetpack Compose project exporter for <strong>RAKINMOBILE</strong> — not a web simulator or fake phone mockup. Inspect every source file, download the full archive, build a real Debug or Release APK, and install it on your OPPO device.
                  </p>
                </div>

                <div className="flex flex-wrap items-center gap-3">
                  <button
                    type="button"
                    onClick={handleDownloadZip}
                    disabled={downloading}
                    className="inline-flex items-center gap-2 rounded-lg bg-[#0A6847] px-5 py-2.5 text-sm font-semibold text-white hover:bg-[#08553a] transition-colors cursor-pointer whitespace-nowrap shrink-0"
                  >
                    <Download className="h-4 w-4" />
                    {downloading ? 'Preparing Archive...' : 'Download Android Project ZIP'}
                  </button>
                  <button
                    type="button"
                    onClick={() => setActiveTab('source')}
                    className="inline-flex items-center gap-2 rounded-lg border border-slate-200 dark:border-slate-700 bg-white dark:bg-[#13181D] px-5 py-2.5 text-sm font-medium text-slate-800 dark:text-slate-200 hover:bg-slate-50 dark:hover:bg-slate-800 transition-colors cursor-pointer whitespace-nowrap shrink-0"
                  >
                    <FolderOpen className="h-4 w-4" />
                    Browse Source Files
                  </button>
                </div>
              </div>

              {/* Real generated launcher icon preview card */}
              <div className="rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-[#13181D] p-7 flex flex-col items-center justify-center text-center gap-4">
                <div className="flex items-center gap-4">
                  <LauncherIconPreview path="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" label="Squircle" />
                  <LauncherIconPreview path="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" label="Round" />
                </div>
                <div>
                  <div className="text-sm font-semibold text-slate-900 dark:text-white">Adaptive Launcher Assets</div>
                  <div className="text-xs text-slate-500 dark:text-slate-400 mt-1">
                    Vector adaptive, monochrome &amp; 5-density PNG mipmaps
                  </div>
                </div>
              </div>
            </section>

            {/* Real project metrics strip */}
            <section className="grid grid-cols-2 lg:grid-cols-4 gap-4">
              {[
                {label: 'Project Files', value: loading ? '—' : String(manifest?.totalFiles ?? 0), sub: 'Verified in /android'},
                {label: 'Kotlin Sources', value: loading ? '—' : String(kotlinCount), sub: 'Compose & ViewModel'},
                {label: 'Icon & Drawable Assets', value: loading ? '—' : String(iconCount), sub: 'mdpi to xxxhdpi + vector'},
                {label: 'Archive Uncompressed', value: loading ? '—' : formatBytes(manifest?.totalBytes ?? 0), sub: 'API 24–35 target'},
              ].map((stat) => (
                <div
                  key={stat.label}
                  className="rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-[#13181D] p-5"
                >
                  <div className="text-xs font-medium text-slate-500 dark:text-slate-400">{stat.label}</div>
                  <div className="mt-1.5 text-2xl font-semibold tabular-nums text-slate-900 dark:text-white">
                    {stat.value}
                  </div>
                  <div className="mt-1 text-xs text-slate-500 dark:text-slate-400">{stat.sub}</div>
                </div>
              ))}
            </section>

            {/* Verified modules table */}
            <section className="rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-[#13181D] overflow-hidden">
              <div className="px-6 py-4 border-b border-slate-200 dark:border-slate-800 flex items-center justify-between gap-4">
                <div>
                  <h2 className="text-base font-semibold text-slate-900 dark:text-white">
                    Included Application Screens
                  </h2>
                  <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">
                    Click any screen row to inspect the actual Kotlin Jetpack Compose source file.
                  </p>
                </div>
              </div>
              <div className="overflow-x-auto">
                <table className="w-full text-left text-sm">
                  <thead className="border-b border-slate-200 dark:border-slate-800 bg-slate-50/70 dark:bg-[#0F1419] text-xs font-medium text-slate-500 dark:text-slate-400">
                    <tr>
                      <th className="px-6 py-3">Section</th>
                      <th className="px-6 py-3">Capabilities</th>
                      <th className="px-6 py-3">Kotlin File</th>
                      <th className="px-6 py-3 text-right">Present</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 dark:divide-slate-800/70">
                    {REQUIRED_MODULES.map((mod) => {
                      const present = filePathSet.has(mod.file);
                      return (
                        <tr
                          key={mod.file}
                          onClick={() => inspectFile(mod.file)}
                          className="hover:bg-slate-50 dark:hover:bg-slate-800/40 cursor-pointer transition-colors"
                        >
                          <td className="px-6 py-3.5 font-medium text-slate-900 dark:text-white whitespace-nowrap">
                            {mod.section}
                          </td>
                          <td className="px-6 py-3.5 text-slate-600 dark:text-slate-400">
                            {mod.summary}
                          </td>
                          <td className="px-6 py-3.5 font-mono text-xs text-slate-500 dark:text-slate-400 whitespace-nowrap">
                            {mod.file.split('/').pop()}
                          </td>
                          <td className="px-6 py-3.5 text-right whitespace-nowrap">
                            {present ? (
                              <span className="inline-flex items-center gap-1 text-xs font-medium text-[#0A6847] dark:text-[#34D399]">
                                <Check className="h-3.5 w-3.5" /> Ready
                              </span>
                            ) : (
                              <span className="text-xs text-slate-400">Checking</span>
                            )}
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            </section>

            {/* Build configuration summary */}
            <section className="rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-[#13181D] p-6">
              <h2 className="text-base font-semibold text-slate-900 dark:text-white mb-4">
                Android Build Configuration
              </h2>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-x-10 divide-y md:divide-y-0 divide-slate-100 dark:divide-slate-800/70 text-sm">
                <div className="divide-y divide-slate-100 dark:divide-slate-800/70">
                  <SpecRow label="Application Name" value="RAKINMOBILE" />
                  <SpecRow label="Package Name" value="com.rakin.rakinmobile" mono />
                  <SpecRow label="Developer" value="RAKIN" />
                  <SpecRow label="Version" value="1.0.0 (versionCode 1)" mono />
                </div>
                <div className="divide-y divide-slate-100 dark:divide-slate-800/70">
                  <SpecRow label="AGP / Gradle" value="8.7.3 / 8.11.1" mono />
                  <SpecRow label="Kotlin / Compose BOM" value="2.0.21 / 2024.12.01" mono />
                  <SpecRow label="SDK Range" value="minSdk 24 · compile/target 35" mono />
                  <SpecRow label="Languages" value="English, বাংলা, हिन्दी" />
                </div>
              </div>
            </section>
          </div>
        )}

        {activeTab === 'source' && manifest && (
          <SourceExplorer files={manifest.files} initialPath={jumpFilePath} />
        )}

        {activeTab === 'build' && (
          <BuildGuide mode="build" onDownloadZip={handleDownloadZip} />
        )}

        {activeTab === 'oppo' && (
          <BuildGuide mode="oppo" onDownloadZip={handleDownloadZip} />
        )}
      </main>

      <footer className="mt-12 border-t border-slate-200 dark:border-slate-800">
        <div className="mx-auto max-w-6xl px-6 py-6 flex flex-wrap items-center justify-between gap-4 text-xs text-slate-500 dark:text-slate-400">
          <span>RAKINMOBILE · Made by RAKIN · Native Android Studio Project (Kotlin &amp; Jetpack Compose)</span>
          <span>Package ID: com.rakin.rakinmobile</span>
        </div>
      </footer>
    </div>
  );
}

function SpecRow({label, value, mono = false}: {label: string; value: string; mono?: boolean}) {
  return (
    <div className="py-2.5 flex items-center justify-between gap-4">
      <span className="text-slate-500 dark:text-slate-400">{label}</span>
      <span className={`font-medium text-slate-900 dark:text-slate-100 text-right ${mono ? 'font-mono text-xs tabular-nums' : ''}`}>
        {value}
      </span>
    </div>
  );
}

function LauncherIconPreview({path, label}: {path: string; label: string}) {
  const [dataUrl, setDataUrl] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    fetch(`/api/file?path=${encodeURIComponent(path)}`)
      .then((res) => (res.ok ? res.json() : null))
      .then((data) => {
        if (active && data?.dataUrl) setDataUrl(data.dataUrl);
      })
      .catch(() => {});
    return () => {
      active = false;
    };
  }, [path]);

  return (
    <div className="flex flex-col items-center gap-2">
      {dataUrl ? (
        <img
          src={dataUrl}
          alt={`RAKINMOBILE ${label} launcher icon`}
          referrerPolicy="no-referrer"
          className="h-20 w-20 object-contain"
        />
      ) : (
        <div className="h-20 w-20 rounded-2xl bg-[#0E2F24] flex items-center justify-center text-white text-2xl font-bold">
          R
        </div>
      )}
      <span className="text-[11px] text-slate-500 dark:text-slate-400">{label}</span>
    </div>
  );
}
