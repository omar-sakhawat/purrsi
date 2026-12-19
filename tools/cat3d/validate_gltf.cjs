// Khronos glTF Validator is installed by CI, not bundled with the app.
// A valid file can still have visual/animation defects: render/device QA remains mandatory.
const fs = require('node:fs');
const validator = require('gltf-validator');
async function main() {
  const [input, output] = process.argv.slice(2);
  if (!input || !output) throw Error('Usage: node validate_gltf.cjs input.glb report.json');
  const report = await validator.validateBytes(new Uint8Array(fs.readFileSync(input)), {uri: input, maxIssues: 10000});
  fs.writeFileSync(output, JSON.stringify(report, null, 2));
  const s = report.issues;
  console.log(`Khronos glTF Validator: ${s.numErrors} errors, ${s.numWarnings} warnings, ${s.numInfos} infos, ${s.numHints} hints; report ${output}`);
  if (s.numErrors) process.exitCode = 1;
}
main().catch(err => { console.error(err.message); process.exitCode = 2; });
