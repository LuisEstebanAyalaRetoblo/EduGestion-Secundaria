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
