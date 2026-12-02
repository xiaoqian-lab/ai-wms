import { test } from 'node:test'
import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'

const source = (await readFile(new URL('../src/stores/authState.js', import.meta.url), 'utf8'))
    .replace("import { reactive } from 'vue'", 'const reactive = value => value')
const storage = () => { const map = new Map(); return { getItem:k=>map.get(k) ?? null, setItem:(k,v)=>map.set(k,v), removeItem:k=>map.delete(k) } }
const token = exp => 'header.' + Buffer.from(JSON.stringify({exp})).toString('base64url') + '.signature'
let sequence = 0
async function loadState() { return import('data:text/javascript;base64,' + Buffer.from(source + '\n// ' + sequence++).toString('base64')) }

test('valid token survives a new page session; expiry clears it and notifies once', async t => {
    globalThis.localStorage = storage()
    globalThis.sessionStorage = storage()
    let now = 1800000000000
    t.mock.method(Date, 'now', () => now)
    let timer
    t.mock.method(globalThis, 'setTimeout', callback => { timer = callback; return 1 })
    t.mock.method(globalThis, 'clearTimeout', () => {})
    const state = await loadState()
    const jwt = token(now / 1000 + 300 * 60)
    state.setToken(jwt)
    assert.equal(localStorage.getItem(state.loginSessionKey), jwt)
    globalThis.sessionStorage = storage()
    const reopened = await loadState()
    assert.equal(reopened.getToken(), jwt)
    let expired = 0
    reopened.onSessionExpired(() => expired++)
    now += 300 * 60 * 1000
    timer()
    assert.equal(reopened.getToken(), null)
    assert.equal(localStorage.getItem(state.loginSessionKey), null)
    assert.equal(expired, 1)
    reopened.expireSession(jwt)
    assert.equal(expired, 1)
})

test('legacy session token migrates; stale responses cannot clear a new login', async t => {
    globalThis.localStorage = storage()
    globalThis.sessionStorage = storage()
    t.mock.method(globalThis, 'setTimeout', () => 1)
    t.mock.method(globalThis, 'clearTimeout', () => {})
    const state = await loadState()
    const jwt = token(Math.floor(Date.now()/1000) + 3600)
    sessionStorage.setItem(state.loginSessionKey, jwt)
    assert.equal(state.getToken(), jwt)
    assert.equal(sessionStorage.getItem(state.loginSessionKey), null)
    const newer = token(Math.floor(Date.now()/1000) + 7200)
    state.setToken(newer)
    state.expireSession(jwt)
    assert.equal(state.getToken(), newer)
    state.logout()
    assert.equal(state.getToken(), null)
})

test('server 401 expires the session once, but failed login does not', async t => {
    globalThis.localStorage = storage()
    globalThis.sessionStorage = storage()
    t.mock.method(globalThis, 'setTimeout', () => 1)
    t.mock.method(globalThis, 'clearTimeout', () => {})
    const state = await loadState()
    globalThis.__authTestState = state
    const requestSource = (await readFile(new URL('../src/utils/request.js', import.meta.url), 'utf8'))
        .replace("import { getToken, expireSession } from '@/stores/authState'", 'const { getToken, expireSession } = globalThis.__authTestState')
    const {default:request} = await import('data:text/javascript;base64,' + Buffer.from(requestSource).toString('base64'))
    const jwt = token(Math.floor(Date.now()/1000) + 3600)
    state.setToken(jwt)
    let expired = 0
    state.onSessionExpired(() => expired++)
    t.mock.method(globalThis, 'fetch', async () => new Response(JSON.stringify({message:'登录已过期'}), {status:401}))
    await assert.rejects(request({url:'/sessions',baseURL:'/api',method:'post'}), /登录已过期/)
    assert.equal(state.getToken(), jwt)
    await Promise.allSettled([request({url:'/me',baseURL:'/api'}), request({url:'/me',baseURL:'/api'})])
    assert.equal(state.getToken(), null)
    assert.equal(expired, 1)
})

test('expired or malformed persisted tokens cannot authenticate', async t => {
    globalThis.localStorage = storage()
    globalThis.sessionStorage = storage()
    t.mock.method(globalThis, 'clearTimeout', () => {})
    const state = await loadState()
    localStorage.setItem(state.loginSessionKey, token(Math.floor(Date.now()/1000) - 1))
    assert.equal(state.getToken(), null)
    localStorage.setItem(state.loginSessionKey, 'malformed')
    assert.equal(state.getToken(), null)
    assert.throws(() => state.setToken('malformed'), /无效或已过期/)
})

test('route guard skips login for valid sessions and redirects on expiration', async t => {
    globalThis.localStorage = storage()
    globalThis.sessionStorage = storage()
    let now = 1800000000000
    t.mock.method(Date, 'now', () => now)
    let timer
    t.mock.method(globalThis, 'setTimeout', callback => {timer = callback; return 1})
    t.mock.method(globalThis, 'clearTimeout', () => {})
    const state = await loadState()
    let guard
    const redirects = []
    const router = {currentRoute:{value:{path:'/suppliers'}},beforeEach:fn=>guard=fn,replace:path=>redirects.push(path)}
    let currentUser = {admin:true,menus:[]}
    globalThis.__guardTest = {router, ...state, loadMe:async()=>{state.session.user=currentUser}}
    globalThis.window = {addEventListener:()=>{}}
    let guardSource = await readFile(new URL('../src/premission.js', import.meta.url), 'utf8')
    guardSource = guardSource.replace(/^import .*$/gm, '')
    guardSource = 'const {router, loadMe, session, getToken, logout, onSessionExpired} = globalThis.__guardTest\n' + guardSource
    await import('data:text/javascript;base64,' + Buffer.from(guardSource).toString('base64'))
    assert.equal(await guard({path:'/suppliers'}), '/login')
    state.setToken(token(now/1000+60))
    assert.equal(await guard({path:'/login'}), '/index')
    assert.equal(await guard({path:'/suppliers'}), true)
    assert.equal(await guard({path:'/customers'}), true)
    currentUser = {admin:false,menus:[]}
    assert.equal(await guard({path:'/customers'}), '/index')
    currentUser = {admin:false,menus:[{path:'/customers'}]}
    assert.equal(await guard({path:'/customers'}), true)
    assert.equal(await guard({path:'/index'}), '/customers')
    currentUser = {admin:false,menus:[{path:'/index'},{path:'/customers'}]}
    assert.equal(await guard({path:'/index'}), true)
    now += 60000
    timer()
    assert.deepEqual(redirects, ['/login'])
    assert.equal(await guard({path:'/index'}), '/login')
})
