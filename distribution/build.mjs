// Assemble the static demo and the exact published artifacts, never rebuild an old release from main.
import { createHash } from 'node:crypto'
import { cp, mkdir, readFile, writeFile, readdir } from 'node:fs/promises'
import { join } from 'node:path'
import assert from 'node:assert/strict'

const project = 'basair-arabic-search'
const group = 'io.github.hassan-algohharey'
const output = 'build/site'
const download = 'https://github.com/Hassan-Algohharey/' + project + '/releases/download/'
const digest = (algorithm, bytes) => createHash(algorithm).update(bytes).digest('hex')
const versions = (await readdir('distribution')).filter(v => /^\d+\.\d+\.\d+$/.test(v))
assert(versions.length > 0)
await cp('site', output, { recursive: true })

for (const version of versions) {
  const name = project + '-' + version
  const dest = join(output, 'maven', ...group.split('.'), project, version)
  await mkdir(dest, { recursive: true })
  const artifacts = new Map()
  for (const ext of ['.module', '.pom']) {
    const file = name + ext
    artifacts.set(file, await readFile(join('distribution', version, file)))
  }
  const metadata = JSON.parse(artifacts.get(name + '.module'))
  assert.equal(metadata.component.group, group)
  assert.equal(metadata.component.module, project)
  assert.equal(metadata.component.version, version)
  for (const file of metadata.variants.flatMap(v => v.files)) {
    assert([name + '.jar', name + '-sources.jar'].includes(file.name))
    if (!artifacts.has(file.name)) {
      const res = await fetch(download + 'v' + version + '/' + file.name)
      assert(res.ok, 'Cannot download ' + file.name + ' (HTTP ' + res.status + ')')
      artifacts.set(file.name, Buffer.from(await res.arrayBuffer()))
    }
    assert.equal(digest('sha256', artifacts.get(file.name)), file.sha256)
  }
  assert.equal(artifacts.size, 4)
  for (const [file, bytes] of artifacts) {
    await writeFile(join(dest, file), bytes)
    for (const algorithm of ['sha1', 'sha256', 'sha512']) {
      await writeFile(join(dest, file + '.' + algorithm), digest(algorithm, bytes))
    }
    console.log(file, digest('sha256', bytes))
  }
}
