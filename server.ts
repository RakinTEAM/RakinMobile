import express from 'express';
import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import JSZip from 'jszip';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const ANDROID_ROOT = path.resolve(__dirname, 'android');
const DIST_ROOT = path.resolve(__dirname, 'dist');

const TEXT_EXTENSIONS = new Set([
  '.kt',
  '.kts',
  '.xml',
  '.toml',
  '.properties',
  '.pro',
  '.yml',
  '.yaml',
  '.md',
  '.gitignore',
  '.txt',
]);

function isTextFile(relPath: string): boolean {
  const base = path.basename(relPath);
  if (base === '.gitignore') return true;
  return TEXT_EXTENSIONS.has(path.extname(relPath).toLowerCase());
}

function getCategory(relPath: string): string {
  if (relPath.endsWith('.kt')) return 'Kotlin';
  if (relPath.endsWith('.kts') || relPath.endsWith('.toml') || relPath.endsWith('.properties') || relPath.endsWith('.pro')) {
    return 'Gradle';
  }
  if (relPath.includes('/res/values')) return 'Strings & Theme';
  if (relPath.includes('/res/mipmap') || relPath.includes('/res/drawable')) return 'Icons & Drawables';
  if (relPath.endsWith('AndroidManifest.xml') || relPath.includes('/res/xml/')) return 'Manifest & Config';
  if (relPath.includes('.github/workflows/')) return 'CI Workflow';
  return 'Project Docs';
}

interface ProjectFileEntry {
  path: string;
  size: number;
  category: string;
  isText: boolean;
}

function walkAndroidFiles(dir: string, base: string): ProjectFileEntry[] {
  if (!fs.existsSync(dir)) return [];
  const entries = fs.readdirSync(dir, {withFileTypes: true});
  const result: ProjectFileEntry[] = [];
  for (const entry of entries) {
    const full = path.join(dir, entry.name);
    const rel = path.relative(base, full).split(path.sep).join('/');
    if (entry.isDirectory()) {
      result.push(...walkAndroidFiles(full, base));
    } else if (entry.isFile()) {
      const stat = fs.statSync(full);
      result.push({
        path: rel,
        size: stat.size,
        category: getCategory(rel),
        isText: isTextFile(rel),
      });
    }
  }
  return result.sort((a, b) => a.path.localeCompare(b.path));
}

function resolveSafeAndroidPath(relPath: string): string | null {
  if (!relPath || relPath.includes('\0')) return null;
  const normalized = path.normalize(relPath).replace(/^(\.\.(\/|\\|$))+/, '');
  const resolved = path.resolve(ANDROID_ROOT, normalized);
  if (!resolved.startsWith(ANDROID_ROOT + path.sep)) return null;
  return resolved;
}

async function startServer() {
  const app = express();
  const port = Number(process.env.PORT || 3000);

  app.get('/api/project-files', (_req, res) => {
    try {
      const files = walkAndroidFiles(ANDROID_ROOT, ANDROID_ROOT);
      const totalBytes = files.reduce((sum, f) => sum + f.size, 0);
      res.json({
        name: 'RAKINMOBILE',
        packageName: 'com.rakin.rakinmobile',
        developer: 'RAKIN',
        versionName: '1.0.0',
        versionCode: 1,
        compileSdk: 35,
        minSdk: 24,
        totalFiles: files.length,
        totalBytes,
        apkBuiltInContainer: false,
        files,
      });
    } catch (err) {
      res.status(500).json({error: err instanceof Error ? err.message : 'Failed to list files'});
    }
  });

  app.get('/api/file', (req, res) => {
    const relPath = typeof req.query.path === 'string' ? req.query.path : '';
    const resolved = resolveSafeAndroidPath(relPath);
    if (!resolved || !fs.existsSync(resolved) || !fs.statSync(resolved).isFile()) {
      res.status(404).json({error: 'File not found'});
      return;
    }

    const stat = fs.statSync(resolved);
    if (!isTextFile(relPath)) {
      const ext = path.extname(relPath).toLowerCase();
      if (ext === '.png') {
        const b64 = fs.readFileSync(resolved).toString('base64');
        res.json({
          path: relPath,
          size: stat.size,
          isText: false,
          mimeType: 'image/png',
          dataUrl: `data:image/png;base64,${b64}`,
        });
        return;
      }
      res.json({
        path: relPath,
        size: stat.size,
        isText: false,
        content: null,
      });
      return;
    }

    const content = fs.readFileSync(resolved, 'utf8');
    res.json({
      path: relPath,
      size: stat.size,
      isText: true,
      content,
    });
  });

  app.get('/api/download-zip', async (_req, res) => {
    try {
      const zip = new JSZip();
      const rootFolder = zip.folder('RAKINMOBILE');
      if (!rootFolder) {
        res.status(500).json({error: 'Could not initialize zip archive'});
        return;
      }

      const files = walkAndroidFiles(ANDROID_ROOT, ANDROID_ROOT);
      for (const entry of files) {
        const full = path.join(ANDROID_ROOT, entry.path);
        const buf = fs.readFileSync(full);
        rootFolder.file(entry.path, buf);
      }

      const buffer = await zip.generateAsync({
        type: 'nodebuffer',
        compression: 'DEFLATE',
        compressionOptions: {level: 6},
      });

      res.setHeader('Content-Type', 'application/zip');
      res.setHeader('Content-Disposition', 'attachment; filename="RAKINMOBILE-android-project.zip"');
      res.setHeader('Content-Length', String(buffer.length));
      res.send(buffer);
    } catch (err) {
      res.status(500).json({error: err instanceof Error ? err.message : 'Failed to create ZIP archive'});
    }
  });

  const isProd = process.env.NODE_ENV === 'production' && fs.existsSync(DIST_ROOT);
  if (isProd) {
    app.use(express.static(DIST_ROOT));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(DIST_ROOT, 'index.html'));
    });
  } else {
    const {createServer: createViteServer} = await import('vite');
    const vite = await createViteServer({
      server: {middlewareMode: true},
      appType: 'spa',
    });
    app.use(vite.middlewares);
  }

  app.listen(port, '0.0.0.0', () => {
    console.log(`RAKINMOBILE Project Hub listening on http://localhost:${port}`);
  });
}

startServer().catch((err) => {
  console.error('Server failed to start:', err);
  process.exit(1);
});
