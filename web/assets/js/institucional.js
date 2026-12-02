/* Solo presentación local. Los permisos, formatos y CSRF se verifican en el servidor. */
(function () {
    'use strict';
    var reveal = document.getElementById('revealTemporary');
    if (reveal) reveal.addEventListener('click', function () {
        var field = document.getElementById('temp-password');
        field.type = field.type === 'password' ? 'text' : 'password';
        reveal.textContent = field.type === 'password' ? 'Mostrar contraseña temporal' : 'Ocultar contraseña temporal';
    });
    var type = document.getElementById('documentType');
    if (type) type.addEventListener('change', function () {
        var field = document.getElementById('documentNumber');
        field.pattern = type.value === 'DNI' ? '[0-9]{8}' : type.value === 'CE' ? '[A-Za-z0-9]{6,12}' : '[A-Za-z0-9]{6,20}';
        field.title = type.value === 'DNI' ? 'DNI: ocho dígitos, incluidos ceros iniciales' : 'Formato alfanumérico según el tipo de documento';
    });
}());

var menuButton=document.getElementById('menuButton');if(menuButton)menuButton.addEventListener('click',function(){var nav=document.getElementById('navigation');var shown=nav.classList.toggle('open');menuButton.setAttribute('aria-expanded',String(shown));});

/* Componentes compartidos de personas. El servidor decide permisos y cambios de identidad. */
(function(){
 'use strict';
 document.querySelectorAll('form').forEach(function(form){
  var type=form.querySelector('[name="tipo"]'),country=form.querySelector('[name="pais"]'),number=form.querySelector('[name="numero"]'),birth=form.querySelector('[name="nacimiento"]');
  if(type&&country&&number){
   function documentRules(forceCountry){var t=type.value;number.pattern=t==='DNI'?'[0-9]{8}':t==='CE'?'[A-Za-z0-9]{6,12}':'[A-Za-z0-9]{6,20}';number.maxLength=t==='DNI'?8:t==='CE'?12:20;number.title=t==='DNI'?'DNI: exactamente ocho dígitos':t==='CE'?'Carné peruano: 6–12 caracteres alfanuméricos':'Pasaporte: 6–20 caracteres alfanuméricos';if(forceCountry&&t==='DNI')country.value='PE';}
   documentRules(false);function countryRules(){if(type.value==='DNI')country.value='PE';country.setCustomValidity(type.value==='CE'&&country.value!=='PE'?'El carné de extranjería admitido es emitido en Perú.':'');}type.addEventListener('change',function(){documentRules(true);countryRules();});country.addEventListener('change',countryRules);
  }
  if(birth){var d=new Date();birth.max=d.getFullYear()+'-'+String(d.getMonth()+1).padStart(2,'0')+'-'+String(d.getDate()).padStart(2,'0');birth.min='1900-01-01';}
  var phoneInput=form.querySelector('[name="telefono"]');if(phoneInput)phoneInput.addEventListener('input',function(){phoneInput.setCustomValidity(phoneInput.value&&!/^[+0-9() .-]{6,25}$/.test(phoneInput.value)?'Revisa el formato del celular.':'');});
  var role=form.querySelector('[name="rol"]');
  if(form.hasAttribute('data-persona-create')&&role){function roleRules(){var academic=role.value==='DOCENTE'||role.value==='ESTUDIANTE';['nombres','apellidos','numero'].forEach(function(k){form.querySelector('[name="'+k+'"]').required=academic;});if(birth)birth.required=role.value==='ESTUDIANTE';var specialty=form.querySelector('[name="especialidad"]'),phone=form.querySelector('[name="telefono"]');if(specialty)specialty.required=role.value==='DOCENTE';if(phone)phone.required=role.value==='DOCENTE';}roleRules();role.addEventListener('change',roleRules);}
  form.addEventListener('invalid',function(e){var span=form.querySelector('[data-error="'+e.target.name+'"]');if(span){span.textContent=e.target.validationMessage;span.setAttribute('role','alert');}},true);
  form.addEventListener('input',function(e){var span=form.querySelector('[data-error="'+e.target.name+'"]');if(span)span.textContent='';});
 });
}());
