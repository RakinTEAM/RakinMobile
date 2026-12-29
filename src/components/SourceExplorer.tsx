import {useEffect, useMemo, useState} from 'react';
import {Check, Copy, Download, FileCode, Image as ImageIcon, Search} from 'lucide-react';
import type {ProjectFileEntry, ProjectFilePayload} from '../types.ts';
import {formatBytes} from '../types.ts';

interface SourceExplorerProps {
  files: ProjectFileEntry[];
  initialPath?: string | null;
}

const CATEGORIES = [
  'All',
  'Kotlin',
  'Gradle',
  'Strings & Theme',
  'Icons & Drawables',
  'Manifest & Config',
  'CI Workflow',
  'Project Docs',
];

export default function SourceExplorer({files, initialPath}: SourceExplorerProps) {
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('All');
  const [selectedPath, setSelectedPath] = useState<string>(
    initialPath || files.find((f) => f.path.endsWith('MainActivity.kt'))?.path || files[0]?.path || ''
  );
  const [payload, setPayload] = useState<ProjectFilePayload | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [copied, setCopied] = useState(false);

  useEffect(() => {
    if (initialPath) {
      setSelectedPath(initialPath);
    }
  }, [initialPath]);

  useEffect(() => {
    if (!selectedPath) return;
    let cancelled = false;
    setLoading(true);
    setError(null);
    fetch(`/api/file?path=${encodeURIComponent(selectedPath)}`)
      .then(async (res) => {
        if (!res.ok) throw new Error('Unable to load file contents.');
        return (await res.json()) as ProjectFilePayload;
      })
      .then((data) => {
        if (!cancelled) setPayload(data);
      })
      .catch((err) => {
        if (!cancelled) setError(err instanceof Error ? err.message : 'Failed to load file.');
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [selectedPath]);

  const filteredFiles = useMemo(() => {
    const q = search.trim().toLowerCase();
    return files.filter((f) => {
      if (category !== 'All' && f.category !== category) return false;
      if (q && !f.path.toLowerCase().includes(q)) return false;
      return true;
    });
  }, [files, category, search]);

  const lines = useMemo(() => {
    if (!payload?.isText || typeof payload.content !== 'string') return [];
    return payload.content.split('\n');
  }, [payload]);

  const handleCopy = async () => {
    if (!payload?.content) return;
    try {
      await navigator.clipboard.writeText(payload.content);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1800);
    } catch {
      // Clipboard blocked in restricted iframe
    }
  };

  const handleDownloadSingle = () => {
    if (!payload?.content) return;
    const blob = new Blob([payload.content], {type: 'text/plain;charset=utf-8'});
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = selectedPath.split('/').pop() || 'file.txt';
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="relative w-full sm:w-80">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Filter Android project files..."
            aria-label="Filter Android project files"
            className="w-full rounded-lg border border-slate-200 dark:border-slate-800 bg-white dark:bg-[#13181D] py-2 pl-9 pr-3 text-sm text-slate-900 dark:text-slate-100 placeholder:text-slate-400 focus:border-[#0A6847] dark:focus:border-[#34D399] focus:outline-none"
          />
        </div>

        <div className="flex flex-wrap items-center gap-1 rounded-lg bg-slate-200/70 dark:bg-slate-800/80 p-1">
          {CATEGORIES.map((cat) => (
            <button
              key={cat}
              type="button"
              onClick={() => setCategory(cat)}
              className={`whitespace-nowrap shrink-0 rounded-md px-2.5 py-1.5 text-xs font-medium transition-colors cursor-pointer ${
                category === cat
                  ? 'bg-white dark:bg-[#13181D] text-slate-900 dark:text-white shadow-sm'
                  : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 dark:hover:text-slate-200'
              }`}
            >
              {cat}
            </button>
          ))}
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-[320px_minmax(0,1fr)] overflow-hidden rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-[#13181D]">
        {/* File sidebar */}
        <aside className="max-h-[680px] overflow-y-auto border-b lg:border-b-0 lg:border-r border-slate-200 dark:border-slate-800">
          <div className="px-4 py-3 text-xs text-slate-500 dark:text-slate-400 border-b border-slate-100 dark:border-slate-800/80 flex items-center justify-between">
            <span>Files in /android</span>
            <span className="tabular-nums font-mono">{filteredFiles.length}</span>
          </div>

          {filteredFiles.length === 0 ? (
            <div className="px-4 py-10 text-center text-sm text-slate-500 dark:text-slate-400">
              No files match your filter.
            </div>
          ) : (
            <ul className="divide-y divide-slate-100 dark:divide-slate-800/60">
              {filteredFiles.map((file) => {
                const active = file.path === selectedPath;
                const fileName = file.path.split('/').pop() || file.path;
                const dir = file.path.slice(0, Math.max(0, file.path.length - fileName.length - 1));
                return (
                  <li key={file.path}>
                    <button
                      type="button"
                      onClick={() => setSelectedPath(file.path)}
                      className={`w-full text-left px-4 py-2.5 transition-colors flex items-start gap-2.5 cursor-pointer ${
                        active
                          ? 'bg-[#0A6847]/10 dark:bg-[#34D399]/10 text-[#0A6847] dark:text-[#34D399]'
                          : 'hover:bg-slate-50 dark:hover:bg-slate-800/50 text-slate-700 dark:text-slate-300'
                      }`}
                    >
                      {file.isText ? (
                        <FileCode className="mt-0.5 h-4 w-4 shrink-0 opacity-75" />
                      ) : (
                        <ImageIcon className="mt-0.5 h-4 w-4 shrink-0 opacity-75" />
                      )}
                      <div className="min-w-0 flex-1">
                        <div className="truncate text-xs font-medium">{fileName}</div>
                        <div className="truncate text-[11px] font-mono text-slate-400 dark:text-slate-500">
                          {dir || '/'}
                        </div>
                      </div>
                      <span className="tabular-nums text-[11px] font-mono text-slate-400 shrink-0">
                        {formatBytes(file.size)}
                      </span>
                    </button>
                  </li>
                );
              })}
            </ul>
          )}
        </aside>

        {/* Code / image viewer */}
        <section className="flex flex-col min-w-0 max-h-[680px]">
          <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-200 dark:border-slate-800 px-4 py-3 bg-slate-50/70 dark:bg-[#0F1419]">
            <div className="min-w-0">
              <div className="truncate font-mono text-xs font-medium text-slate-900 dark:text-slate-100">
                {selectedPath || 'Select a file'}
              </div>
              {payload && (
                <div className="text-[11px] text-slate-500 dark:text-slate-400 tabular-nums mt-0.5">
                  {formatBytes(payload.size)}
                  {payload.isText ? ` · ${lines.length} lines` : ' · Binary asset'}
                </div>
              )}
            </div>

            {payload?.isText && (
              <div className="flex items-center gap-2 shrink-0">
                <button
                  type="button"
                  onClick={handleCopy}
                  className="inline-flex items-center gap-1.5 rounded-md border border-slate-200 dark:border-slate-700 bg-white dark:bg-[#13181D] px-3 py-1.5 text-xs font-medium text-slate-700 dark:text-slate-200 hover:bg-slate-50 dark:hover:bg-slate-800 transition-colors cursor-pointer whitespace-nowrap shrink-0"
                >
                  {copied ? <Check className="h-3.5 w-3.5 text-[#0A6847] dark:text-[#34D399]" /> : <Copy className="h-3.5 w-3.5" />}
                  {copied ? 'Copied' : 'Copy'}
                </button>
                <button
                  type="button"
                  onClick={handleDownloadSingle}
                  className="inline-flex items-center gap-1.5 rounded-md border border-slate-200 dark:border-slate-700 bg-white dark:bg-[#13181D] px-3 py-1.5 text-xs font-medium text-slate-700 dark:text-slate-200 hover:bg-slate-50 dark:hover:bg-slate-800 transition-colors cursor-pointer whitespace-nowrap shrink-0"
                >
                  <Download className="h-3.5 w-3.5" />
                  Save File
                </button>
              </div>
            )}
          </div>

          <div className="flex-1 overflow-auto bg-white dark:bg-[#0D1116]">
            {loading && (
              <div className="p-8 text-sm text-slate-500 dark:text-slate-400">Loading file contents...</div>
            )}
            {error && (
              <div className="p-8 text-sm text-red-600 dark:text-red-400">{error}</div>
            )}
            {!loading && !error && payload?.dataUrl && (
              <div className="flex flex-col items-center justify-center p-12 gap-4">
                <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-slate-100 dark:bg-slate-900/60 p-8">
                  <img
                    src={payload.dataUrl}
                    alt={selectedPath}
                    referrerPolicy="no-referrer"
                    className="h-40 w-40 object-contain"
                  />
                </div>
                <p className="text-xs font-mono text-slate-500 dark:text-slate-400">{selectedPath}</p>
              </div>
            )}
            {!loading && !error && payload?.isText && (
              <pre className="p-4 text-xs leading-6 font-mono text-slate-800 dark:text-slate-200 overflow-x-auto">
                <code>
                  {lines.map((line, i) => (
                    <div key={i} className="flex min-w-max hover:bg-slate-50 dark:hover:bg-slate-800/40">
                      <span className="select-none w-11 pr-4 text-right text-slate-400 dark:text-slate-600 tabular-nums shrink-0">
                        {i + 1}
                      </span>
                      <span className="whitespace-pre">{line || ' '}</span>
                    </div>
                  ))}
                </code>
              </pre>
            )}
          </div>
        </section>
      </div>
    </div>
  );
}
