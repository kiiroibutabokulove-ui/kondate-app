// 献立メーカーをまとめて起動する。この画面を閉じると、全部止まる。
import { spawn } from 'node:child_process'
import { mkdirSync, openSync } from 'node:fs'
import { networkInterfaces } from 'node:os'
import { setTimeout as wait } from 'node:timers/promises'

const APP = 'http://localhost:4173'
const API = 'http://localhost:8080/api/csrf'
const windows = process.platform === 'win32'

process.title = '献立メーカー' // 窓の題名

const isUp = (url) => fetch(url).then((r) => r.ok, () => false)

/** 同じWi-Fiのスマホから開く時の住所 */
function phoneAddresses() {
  return Object.values(networkInterfaces()).flat()
    .filter((n) => n.family === 'IPv4' && !n.internal && /^(192\.168|10|172)\./.test(n.address))
    .map((n) => `http://${n.address}:4173`)
}

mkdirSync(new URL('backend/data/', import.meta.url), { recursive: true })
const log = openSync(new URL('backend/data/start.log', import.meta.url), 'w')

function run(command, folder) {
  const child = spawn(command, { cwd: new URL(folder, import.meta.url), shell: true, stdio: ['ignore', log, log] })
  child.on('exit', () => {
    console.log('\n起動できなかったか、途中で止まりました。くわしい内容は backend/data/start.log にあります。')
    process.exit(1)
  })
}

console.log('献立メーカーを起動しています。20秒ほど待ってください…')
if (!(await isUp(API))) run(windows ? '.\\mvnw.cmd -q spring-boot:run' : 'sh mvnw -q spring-boot:run', 'backend/')
for (let i = 0; !(await isUp(API)); i++) {
  if (i === 180) {
    console.log('時間がかかりすぎています。この画面を閉じて、もう一度起動してください。')
    process.exit(1)
  }
  await wait(1000)
}

const alreadyOpen = await isUp(APP)
if (!alreadyOpen) run('npm run phone', 'frontend/')
while (!(await isUp(APP))) await wait(500)

console.log(`\n起動しました。\n  このパソコン  ${APP}`)
for (const address of phoneAddresses()) console.log(`  スマホ        ${address}`)
if (windows) spawn(`start "" ${APP}`, { shell: true, stdio: 'ignore' })
if (!alreadyOpen) console.log('\n使い終わったら、この画面を閉じてください。')
