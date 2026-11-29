import assert from 'node:assert/strict'
import {test} from 'node:test'
import {readFile} from 'node:fs/promises'
import vm from 'node:vm'
const source=await readFile(new URL('../src/views/wms/goods/index.vue',import.meta.url),'utf8')
const handler=source.slice(source.indexOf('async function remove('),source.indexOf('async function toggle('))
test('toolbar allows multiple selected rows',()=>assert.match(source,/:disabled="selected.length === 0 \|\| busy \|\| loading" @click="remove\(selected\)"/))
async function run(rows,cancel=false){
 const calls=[]
 const context={busy:{value:false},ElMessageBox:{confirm:async message=>{calls.push(['confirm',message]);if(cancel)throw 'cancel'}},deleteGoods:async ids=>calls.push(['batch',Array.from(ids)]),ElMessage:{success:()=>calls.push(['success']),error:()=>calls.push(['error'])},load:async()=>calls.push(['reload'])}
 vm.createContext(context);vm.runInContext(handler,context);await context.remove(rows)
 assert.equal(context.busy.value,false);return calls
}
test('confirmed multi-selection sends every ID and reloads',async()=>{
 const calls=await run([{goodsId:1,goodsName:'A'},{goodsId:2,goodsName:'B'}])
 assert.deepEqual(calls.find(c=>c[0]==='batch'),['batch',[1,2]])
 assert.equal(calls.filter(c=>c[0]==='batch').length,1)
 assert.equal(calls.at(-1)[0],'reload');assert.match(calls[0][1],/2/)
})
test('cancel does not delete; row deletion still works',async()=>{
 const row={goodsId:1,goodsName:'A'}
 assert.deepEqual((await run([row],true)).map(c=>c[0]),['confirm'])
 assert.deepEqual((await run(row)).find(c=>c[0]==='batch'),['batch',[1]])
})

test('actual API uses comma-separated IDs for both single and multiple deletes', async () => {
 const apiSource = await readFile(new URL('../src/api/goods.js', import.meta.url), 'utf8')
 const calls = []
 const context = {request: async options => calls.push(options)}
 vm.createContext(context)
 vm.runInContext(apiSource.replace(/import request[^\n]*\n/, '').replace(/export function/g, 'function'), context)
 await context.deleteGoods([1, 2]); await context.deleteGoods(3)
 assert.deepEqual(calls.map(call => call.url), ['/wms/goods/1,2', '/wms/goods/3'])
 assert.ok(calls.every(call => call.method === 'delete' && call.data === undefined))
})
