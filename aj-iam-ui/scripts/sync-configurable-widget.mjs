import { execFileSync } from 'node:child_process';
import { mkdtempSync, readFileSync, utimesSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const project = fileURLToPath(new URL('../', import.meta.url));
const name = '@ajax-js/configurable-widget';
const npm = process.env.npm_execpath;

function manifest(dir) {
  return JSON.parse(readFileSync(join(dir, 'package.json'), 'utf8'));
}

function run(args, cwd = project) {
  execFileSync(process.execPath, [npm, ...args], { cwd, stdio: 'inherit' });
}

function sync() {
  const [arg, ...extra] = process.argv.slice(2);
  if (!npm || extra.length || (arg?.startsWith('-') && arg !== '--registry'))
    throw new Error('用法：npm run sync:widget [-- --registry | -- <组件库目录>]');

  const pkg = manifest(project);
  const version = pkg.devDependencies?.[name] ?? pkg.dependencies?.[name];
  if (!version) throw new Error(`项目未声明 ${name} 的版本。`);

  let spec = `${name}@${version}`;
  if (arg !== '--registry') {
    const widget = resolve(project, arg ?? '../../aj-smart-code-platform/aj-configurable-widget');
    const local = manifest(widget);
    if (local.name !== name || local.version !== version)
      throw new Error(`本地包 ${local.name}@${local.version} 与项目声明的 ${spec} 不一致。`);

    const output = mkdtempSync(join(tmpdir(), 'iam-widget-'));
    run(['pack', '--foreground-scripts', '--pack-destination', output], widget);
    spec = join(output, `ajax-js-configurable-widget-${version}.tgz`);
  }

  run(['install', '--no-save', '--legacy-peer-deps', '--no-audit', '--no-fund', spec]);
  const installed = manifest(join(project, 'node_modules', name));
  if (installed.name !== name || installed.version !== version)
    throw new Error(`安装结果与 ${name}@${version} 不一致。`);

  // 同版本重新打包不会改变锁文件，刷新缓存并通知运行中的 Vite。
  run(['exec', '--', 'vite', 'optimize', '--force']);
  const now = new Date();
  utimesSync(join(project, 'vite.config.ts'), now, now);
  run(['run', 'build']);
  console.log(`已同步 ${name}@${version}，来源：${spec}`);
}

try {
  sync();
} catch (error) {
  console.error('同步失败：', error.message);
  process.exitCode = 1;
}
