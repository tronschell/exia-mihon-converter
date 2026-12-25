// Starts each translated extension and asks for its sources, as the app does when it's added. Prints one line per file:
// "ok <file>" or "bad <file> <why>". Usage: node harness/check.mjs <extension.js>...
import { load, call } from './host.mjs';

const waited = (promise, ms) => Promise.race([promise, new Promise((_, no) => setTimeout(() => no(new Error('no answer')), ms).unref())]);
for (const file of process.argv.slice(2)) {
  let why = null;
  try {
    globalThis.exiaCall = undefined;
    await load(file);
    const reply = await waited(call({ method: 'sources' }), 20000);
    if (reply.error) why = reply.error;
    else if (!reply.ok?.length) why = 'no sources';
  } catch (e) { why = String(e); }
  console.log(why ? `bad\t${file}\t${why.replace(/\s+/g, ' ').slice(0, 300)}` : `ok\t${file}`);
}
process.exit(0);
