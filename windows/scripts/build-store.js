'use strict';

const fs = require('fs');
const path = require('path');
const { spawnSync } = require('child_process');

const rootDir = path.resolve(__dirname, '..');
const flagsPath = path.join(rootDir, 'build-flags.json');
const originalFlags = fs.existsSync(flagsPath)
  ? fs.readFileSync(flagsPath, 'utf8')
  : '{"storeEdition":false}\n';

let exitCode = 1;
try {
  fs.writeFileSync(flagsPath, '{"storeEdition":true}\n', 'utf8');
  const env = { ...process.env, CSC_IDENTITY_AUTO_DISCOVERY: 'false' };
  const cmd = process.platform === 'win32' ? 'npx.cmd' : 'npx';
  const result = spawnSync(
    cmd,
    ['electron-builder', '--win', 'appx', '--x64', '--config', 'build-store.json'],
    {
      cwd: rootDir,
      stdio: 'inherit',
      env,
      shell: process.platform === 'win32'
    }
  );
  if (result.error) throw result.error;
  exitCode = typeof result.status === 'number' ? result.status : 1;
} finally {
  fs.writeFileSync(flagsPath, originalFlags.includes('false') ? originalFlags : '{"storeEdition":false}\n', 'utf8');
}

process.exit(exitCode);
