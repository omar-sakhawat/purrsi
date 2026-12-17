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
  if (failed) process.exitCode = 1;
})();
