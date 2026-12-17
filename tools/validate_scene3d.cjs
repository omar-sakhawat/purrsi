// CI guard for experimental, self-contained QA scenes. This does not assess artistic quality.
const fs = require('fs');
const path = require('path');
const validator = require('gltf-validator');
const worlds = ['ocean', 'sakura', 'synthwave', 'cyber', 'arcade', 'holo', 'ember', 'gold', 'noir', 'glass', 'nothing', 'brutal', 'matrix'];
const animations = ['idle', 'walk', 'sit', 'sleep', 'wave', 'meow', 'dance'];
(async () => {
  let failed = false;
  for (const world of worlds) {
    const file = path.join('app/src/qa/assets/scene3d', `${world}_world.glb`);
    try {
      const bytes = fs.readFileSync(file);
      const result = await validator.validateBytes(new Uint8Array(bytes), { uri: file, maxIssues: 50 });
      const jsonLength = bytes.readUInt32LE(12);
      const json = JSON.parse(bytes.subarray(20, 20 + jsonLength).toString('utf8'));
      const names = new Set((json.animations || []).map(animation => animation.name));
      const missing = animations.filter(name => !names.has(name));
      const external = (json.buffers || []).some(buffer => buffer.uri) || (json.images || []).some(image => image.uri);
      console.log(`${world}: errors=${result.issues.numErrors}, warnings=${result.issues.numWarnings}, missing clips=${missing.join(',') || 'none'}, external=${external}`);
      if (result.issues.numErrors || missing.length || external) {
        failed = true;
        for (const issue of result.issues.messages.filter(issue => issue.severity === 0)) console.error(issue.code, issue.pointer, issue.message);
      }
    } catch (error) {
      failed = true;
      console.error(`${world}: ${error.message}`);
    }
  }
  try {
    const file = 'app/src/qa/assets/scene3d/riggedcat_world.glb';
    const bytes = fs.readFileSync(file);
    const result = await validator.validateBytes(new Uint8Array(bytes), { uri: file, maxIssues: 50 });
    const jsonLength = bytes.readUInt32LE(12);
    const json = JSON.parse(bytes.subarray(20, 20 + jsonLength).toString('utf8'));
    const names = new Set((json.animations || []).map(animation => animation.name));
    const missing = ['idle', 'walk', 'sit', 'sleep', 'call'].filter(name => !names.has(name));
    const external = (json.buffers || []).some(buffer => buffer.uri) || (json.images || []).some(image => image.uri);
    const roots = json.scenes[json.scene || 0].nodes.map(index => json.nodes[index].name);
    const lodOk = roots.includes('cat_LOD0') && !roots.includes('cat_LOD1');
    console.log(`rigged cat: errors=${result.issues.numErrors}, warnings=${result.issues.numWarnings}, missing=${missing.join(',') || 'none'}, external=${external}, lodOk=${lodOk}`);
    if (result.issues.numErrors || missing.length || external || !lodOk || !json.skins?.length) failed = true;
  } catch (error) {
    failed = true;
    console.error(`rigged cat: ${error.message}`);
  }
  for (const world of worlds) {
    try {
      const file = `app/src/qa/assets/scene3d/${world}_rigged_world.glb`;
      const bytes = fs.readFileSync(file);
      const result = await validator.validateBytes(new Uint8Array(bytes), { uri: file, maxIssues: 50 });
      const json = JSON.parse(bytes.subarray(20, 20 + bytes.readUInt32LE(12)).toString('utf8'));
      const names = new Set((json.animations || []).map(animation => animation.name));
      const external = (json.buffers || []).some(buffer => buffer.uri) || (json.images || []).some(image => image.uri);
      console.log(`${world} rigged: errors=${result.issues.numErrors}, warnings=${result.issues.numWarnings}, external=${external}`);
      if (result.issues.numErrors || external || !json.skins?.length || !names.has('idle')) failed = true;
    } catch (error) { failed = true; console.error(`${world} rigged: ${error.message}`); }
  }
  try {
    const file = 'app/src/qa/assets/scene3d/mainecat_world.glb';
    const bytes = fs.readFileSync(file);
    const result = await validator.validateBytes(new Uint8Array(bytes), { uri: file, maxIssues: 50 });
    const json = JSON.parse(bytes.subarray(20, 20 + bytes.readUInt32LE(12)).toString('utf8'));
    const names = new Set((json.animations || []).map(animation => animation.name));
    const external = (json.buffers || []).some(buffer => buffer.uri) || (json.images || []).some(image => image.uri);
    console.log(`maine cat: errors=${result.issues.numErrors}, warnings=${result.issues.numWarnings}, external=${external}`);
    if (result.issues.numErrors || external || !json.skins?.length || !['idle','walk','sleep'].every(name => names.has(name))) failed = true;
  } catch (error) { failed = true; console.error(`maine cat: ${error.message}`); }
  if (failed) process.exitCode = 1;
})();
