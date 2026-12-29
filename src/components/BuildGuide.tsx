import {useState} from 'react';
import {Check, Copy, Download} from 'lucide-react';

interface BuildGuideProps {
  mode: 'build' | 'oppo';
  onDownloadZip: () => void;
}

function CopyCommand({command}: {command: string}) {
  const [copied, setCopied] = useState(false);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(command);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1600);
    } catch {
      // Ignore if clipboard unavailable
    }
  };

  return (
    <div className="flex items-center justify-between gap-3 rounded-lg border border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-[#0B0F13] px-3.5 py-2.5">
      <code className="text-xs font-mono text-slate-800 dark:text-slate-200 overflow-x-auto whitespace-nowrap">
        {command}
      </code>
      <button
        type="button"
        onClick={handleCopy}
        aria-label="Copy command"
        className="inline-flex items-center gap-1 rounded px-2 py-1 text-xs font-medium text-slate-600 dark:text-slate-400 hover:bg-slate-200/60 dark:hover:bg-slate-800 cursor-pointer shrink-0"
      >
        {copied ? <Check className="h-3.5 w-3.5 text-[#0A6847] dark:text-[#34D399]" /> : <Copy className="h-3.5 w-3.5" />}
        {copied ? 'Copied' : 'Copy'}
      </button>
    </div>
  );
}

export default function BuildGuide({mode, onDownloadZip}: BuildGuideProps) {
  if (mode === 'oppo') {
    return (
      <div className="max-w-3xl space-y-8">
        <div>
          <h2 className="text-2xl font-semibold tracking-tight text-slate-900 dark:text-white">
            Installing RAKINMOBILE on OPPO Phones
          </h2>
          <p className="mt-2 text-sm leading-relaxed text-slate-600 dark:text-slate-400">
            Follow these steps once you have compiled <code className="font-mono text-slate-800 dark:text-slate-200">app-debug.apk</code> or <code className="font-mono text-slate-800 dark:text-slate-200">app-release.apk</code> via Android Studio, Gradle, or GitHub Actions.
          </p>
        </div>

        <ol className="divide-y divide-slate-200 dark:divide-slate-800 border-y border-slate-200 dark:border-slate-800">
          {[
            {
              title: '01. Transfer the APK to your OPPO device',
              body: 'Copy app-debug.apk (or your signed app-release.apk) to your phone using a USB cable, Google Drive, or download it directly from your GitHub Actions artifact zip.',
            },
            {
              title: '02. Open the APK from My Files',
              body: 'Launch the My Files (or File Manager) app on ColorOS, locate the Downloads folder, and tap the RAKINMOBILE APK file.',
            },
            {
              title: '03. Allow unknown app installs',
              body: 'When ColorOS prompts that installing from this source is restricted, tap Settings and enable Allow from this source for My Files (or your browser).',
            },
            {
              title: '04. Complete installation',
              body: 'Return to the installer and tap Install. If Google Play Protect shows a warning because the APK was compiled personally rather than downloaded from the Play Store, tap More details and choose Install anyway.',
            },
            {
              title: '05. Launch and grant optional permissions',
              body: 'Open RAKINMOBILE from your app drawer. Inside the Notifications screen, you can optionally grant notification access on Android 13–15 (ColorOS 13–15) to receive local alerts.',
            },
          ].map((step) => (
            <li key={step.title} className="py-5">
              <h3 className="text-base font-semibold text-slate-900 dark:text-white">{step.title}</h3>
              <p className="mt-1.5 text-sm leading-relaxed text-slate-600 dark:text-slate-400">{step.body}</p>
            </li>
          ))}
        </ol>

        <div className="rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-[#13181D] p-6 space-y-3">
          <h3 className="text-base font-semibold text-slate-900 dark:text-white">
            ColorOS Hardware & Display Tuning
          </h3>
          <div className="divide-y divide-slate-100 dark:divide-slate-800/80 text-sm">
            <div className="py-2.5 flex justify-between gap-4">
              <span className="text-slate-600 dark:text-slate-400">Punch-hole cutout insets</span>
              <span className="text-slate-900 dark:text-slate-100 text-right">Handled via WindowInsets.safeDrawing</span>
            </div>
            <div className="py-2.5 flex justify-between gap-4">
              <span className="text-slate-600 dark:text-slate-400">High refresh rate (90Hz / 120Hz)</span>
              <span className="text-slate-900 dark:text-slate-100 text-right">Hardware-accelerated Compose animations</span>
            </div>
            <div className="py-2.5 flex justify-between gap-4">
              <span className="text-slate-600 dark:text-slate-400">Adaptive & monochrome icons</span>
              <span className="text-slate-900 dark:text-slate-100 text-right">Supported for ColorOS icon styles</span>
            </div>
            <div className="py-2.5 flex justify-between gap-4">
              <span className="text-slate-600 dark:text-slate-400">Minimum Android version</span>
              <span className="font-mono tabular-nums text-slate-900 dark:text-slate-100">Android 7.0 (API 24) to 15 (API 35)</span>
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="max-w-3xl space-y-8">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h2 className="text-2xl font-semibold tracking-tight text-slate-900 dark:text-white">
            How to Generate the Real Android APK
          </h2>
          <p className="mt-2 text-sm leading-relaxed text-slate-600 dark:text-slate-400">
            This cloud web container does not include the Android SDK, JDK, or Gradle, so no <code className="font-mono text-slate-800 dark:text-slate-200">.apk</code> binary was compiled here. Download the project zip and pick any build option below.
          </p>
        </div>
        <button
          type="button"
          onClick={onDownloadZip}
          className="inline-flex items-center gap-2 rounded-lg bg-[#0A6847] px-4 py-2 text-sm font-medium text-white hover:bg-[#08553a] transition-colors cursor-pointer whitespace-nowrap shrink-0"
        >
          <Download className="h-4 w-4" />
          Download Project ZIP
        </button>
      </div>

      {/* Option 1 */}
      <section className="rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-[#13181D] p-6 space-y-4">
        <div>
          <h3 className="text-lg font-semibold text-slate-900 dark:text-white">
            01. Android Studio (Recommended)
          </h3>
          <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
            Best for testing, editing Kotlin code, and signing release APKs with a keystore.
          </p>
        </div>
        <ol className="list-decimal list-inside space-y-2 text-sm text-slate-700 dark:text-slate-300 leading-relaxed">
          <li>Extract <strong>RAKINMOBILE-android-project.zip</strong> on your computer.</li>
          <li>Open Android Studio (Ladybug or newer) and select <strong>Open</strong> on the extracted <strong>RAKINMOBILE</strong> folder.</li>
          <li>Wait for Gradle sync to finish (Android Studio installs SDK 35 automatically if needed).</li>
          <li>For a quick installable <strong>Debug APK</strong>: select <strong>Build → Build Bundle(s) / APK(s) → Build APK(s)</strong>.</li>
          <li>For a signed <strong>Release APK</strong>: select <strong>Build → Generate Signed Bundle / APK → APK</strong>, create or select your <code className="font-mono">.jks</code> keystore, and pick <strong>release</strong>.</li>
        </ol>
        <div className="text-xs font-mono text-slate-500 dark:text-slate-400 pt-1">
          Output paths: app/build/outputs/apk/debug/app-debug.apk · app/build/outputs/apk/release/app-release.apk
        </div>
      </section>

      {/* Option 2 */}
      <section className="rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-[#13181D] p-6 space-y-4">
        <div>
          <h3 className="text-lg font-semibold text-slate-900 dark:text-white">
            02. GitHub Actions Cloud Build (No Android Studio Needed)
          </h3>
          <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
            The project includes <code className="font-mono text-slate-800 dark:text-slate-200">.github/workflows/build-apk.yml</code> preconfigured with JDK 17, Android SDK 35, and Gradle 8.11.1.
          </p>
        </div>
        <ol className="list-decimal list-inside space-y-2 text-sm text-slate-700 dark:text-slate-300 leading-relaxed">
          <li>Create a new repository on GitHub and upload all extracted files (including the hidden <code className="font-mono">.github</code> folder).</li>
          <li>Open the <strong>Actions</strong> tab in your GitHub repository.</li>
          <li>Run <strong>Build RAKINMOBILE APK</strong> (or push to <code className="font-mono">main</code> to trigger automatically).</li>
          <li>When the job completes, download <strong>RAKINMOBILE-debug-apk</strong> from the Artifacts section and unzip to get <code className="font-mono">app-debug.apk</code>.</li>
        </ol>
      </section>

      {/* Option 3 */}
      <section className="rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-[#13181D] p-6 space-y-3">
        <div>
          <h3 className="text-lg font-semibold text-slate-900 dark:text-white">
            03. Gradle Command Line
          </h3>
          <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
            Requires JDK 17, Android SDK 35, and Gradle 8.11.1 installed locally.
          </p>
        </div>
        <CopyCommand command="gradle wrapper && ./gradlew assembleDebug" />
        <CopyCommand command="./gradlew assembleRelease" />
      </section>
    </div>
  );
}
