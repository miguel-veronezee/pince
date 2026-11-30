// Verifica links locais em Markdown sem acessar a rede ou alterar arquivos.
const fs = require('node:fs');
const path = require('node:path');
const root = path.resolve(__dirname, '..');
function markdown(dir) {
  return fs.readdirSync(dir, { withFileTypes: true }).flatMap(entry => {
    const file = path.join(dir, entry.name);
    return entry.isDirectory() ? markdown(file) : file.endsWith('.md') ? [file] : [];
  });
}
let errors = 0;
for (const file of [path.join(root, 'README.md'), ...markdown(path.join(root, 'docs'))]) {
  const text = fs.readFileSync(file, 'utf8');
  for (const match of text.matchAll(/\[[^\]]*\]\(([^)]+)\)/g)) {
    let link = match[1].replace(/^<|>$/g, '').split('#')[0];
    if (!link || /^(https?:|mailto:|data:)/.test(link)) continue;
    link = decodeURIComponent(link);
    if (!fs.existsSync(path.resolve(path.dirname(file), link))) {
      console.error(`${path.relative(root, file)}: link ausente: ${link}`);
      errors++;
    }
  }
}
if (errors) process.exitCode = 1;
else console.log('Links locais de README e docs válidos.');
