import {test} from 'node:test'
import assert from 'node:assert/strict'
import {readFile} from 'node:fs/promises'
import vm from 'node:vm'

const source=await readFile(new URL('../src/views/SupplierView.vue',import.meta.url),'utf8')
const handlers=source.slice(source.indexOf('function openImport()'),source.indexOf('async function handleExport()'))
function context(result={success:1,failed:1,errors:['第3行：编码重复']}){
 const calls=[]
 const ref=value=>({value})
 const state={importFile:ref(null),importInput:ref({value:''}),importResult:ref(null),importError:ref(''),importVisible:ref(false),importing:ref(false),page:ref(2),nextTick:fn=>fn(),importSuppliers:async file=>{calls.push(file);return result},load:async()=>calls.push('reload')}
 vm.createContext(state);vm.runInContext(handlers,state)
 return {state,calls}
}

test('file picker rejects wrong extension, empty and oversized files',()=>{
 const {state}=context()
 for(const file of [{name:'a.txt',size:10},{name:'a.xlsx',size:0},{name:'a.xlsx',size:5*1024*1024+1}]){
  state.chooseImportFile({target:{files:[file],value:'file'}})
  assert.equal(state.importFile.value,null);assert.ok(state.importError.value)
 }
 const file={name:'a.XLSX',size:100}
 state.chooseImportFile({target:{files:[file]}})
 assert.equal(state.importFile.value,file)
})

test('partial success keeps errors, clears uploaded file and refreshes list',async()=>{
 const {state,calls}=context()
 state.importFile.value={name:'a.xlsx',size:100}
 await state.submitImport()
 assert.equal(calls.length,2);assert.equal(calls[1],'reload')
 assert.equal(state.importFile.value,null);assert.equal(state.page.value,1)
 assert.equal(state.importResult.value.failed,1);assert.equal(state.importing.value,false)
 await state.submitImport();assert.equal(calls.length,2)
})

test('upload failure is visible and keeps file for retry',async()=>{
 const {state}=context();state.importFile.value={name:'a.xlsx'}
 state.importSuppliers=async()=>{throw new Error('文件格式错误')}
 await state.submitImport()
 assert.equal(state.importError.value,'文件格式错误')
 assert.ok(state.importFile.value);assert.equal(state.importing.value,false)
})

test('actual API sends multipart without overriding browser boundary',async t=>{
 let sent
 globalThis.sessionStorage={getItem:()=>null}
 t.mock.method(globalThis,'fetch',async(url,options)=>{sent={url,options};return new Response(JSON.stringify({code:0,data:{success:1,failed:0,errors:[]}}),{headers:{'Content-Type':'application/json'}})})
 let requestSource=await readFile(new URL('../src/utils/request.js',import.meta.url),'utf8')
 requestSource=requestSource.replace("import { getToken, expireSession } from '@/stores/authState'", "const getToken=()=>null;const expireSession=()=>{}")
 const requestUrl='data:text/javascript;base64,'+Buffer.from(requestSource).toString('base64')
 let apiSource=await readFile(new URL('../src/api/supplier.js',import.meta.url),'utf8')
 apiSource=apiSource.replace("'@/utils/request'",JSON.stringify(requestUrl))
 const api=await import('data:text/javascript;base64,'+Buffer.from(apiSource).toString('base64'))
 const file=new File(['xlsx'],'suppliers.xlsx')
 const result=await api.importSuppliers(file)
 assert.equal(sent.url,'/base/wms/supplier/import');assert.equal(sent.options.method,'POST')
 assert.equal(sent.options.headers['Content-Type'],undefined)
 assert.equal(sent.options.body.get('file').name,'suppliers.xlsx')
 assert.equal(result.success,1)
})
