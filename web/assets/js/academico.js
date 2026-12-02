'use strict';
document.querySelectorAll('[data-academic-filter]').forEach(function(input){input.addEventListener('input',function(){var value=input.value.toLocaleLowerCase('es');input.closest('section').querySelectorAll('tbody tr').forEach(function(row){row.hidden=row.textContent.toLocaleLowerCase('es').indexOf(value)<0;});});});
var menu=document.getElementById('menuButton');if(menu)menu.addEventListener('click',function(){var nav=document.getElementById('navigation');var open=nav.classList.toggle('open');menu.setAttribute('aria-expanded',String(open));});
