/* Prueba del JS real con controles aislados; sin navegador, cuentas ni red. */
const fs=require('fs'),vm=require('vm'),assert=require('assert');
const fields={};for(const name of ['tipo','pais','numero','nacimiento','rol','nombres','apellidos','telefono','especialidad'])fields[name]={name,value:name==='tipo'?'DNI':name==='pais'?'US':name==='rol'?'IT':'',events:{},addEventListener(n,f){this.events[n]=f;},setCustomValidity(v){this.error=v;}};
const error={textContent:'',setAttribute(){}};
const form={events:{},querySelector(q){if(q.startsWith('[data-error='))return error;let m=q.match(/name="([^"]+)"/);return m?fields[m[1]]:null;},hasAttribute(n){return n==='data-persona-create';},addEventListener(n,f){this.events[n]=f;}};
vm.runInNewContext(fs.readFileSync('web/assets/js/institucional.js','utf8'),{document:{getElementById(){return null;},querySelectorAll(){return [form];}},Date,String});
fields.tipo.events.change();assert.equal(fields.pais.value,'PE');assert.equal(fields.numero.pattern,'[0-9]{8}');assert.equal(fields.numero.maxLength,8);
fields.tipo.value='CE';fields.tipo.events.change();fields.pais.value='US';fields.pais.events.change();assert(fields.pais.error);fields.pais.value='PE';fields.pais.events.change();assert.equal(fields.pais.error,'');
fields.tipo.value='PASAPORTE';fields.tipo.events.change();fields.pais.value='US';fields.pais.events.change();assert.equal(fields.pais.value,'US');assert.equal(fields.numero.maxLength,20);assert(fields.nacimiento.max);
for(const role of ['IT','DIRECTOR','DOCENTE','ESTUDIANTE']){fields.rol.value=role;fields.rol.events.change();assert.equal(fields.nombres.required,['DOCENTE','ESTUDIANTE'].includes(role));assert.equal(fields.especialidad.required,role==='DOCENTE');}
fields.telefono.value='abcdef';fields.telefono.events.input();assert(fields.telefono.error);fields.telefono.value='+51 999 111 222';fields.telefono.events.input();assert.equal(fields.telefono.error,'');
form.events.invalid({target:{name:'numero',validationMessage:'DNI inválido'}});assert.equal(error.textContent,'DNI inválido');form.events.input({target:{name:'numero'}});assert.equal(error.textContent,'');
console.log('OK: frontend real, reglas DNI/CE/pasaporte/país, nacimiento, cuatro roles, celular y errores junto al campo.');
