var socket = io("https://prestan2.com:3004");
socket.on('connect', function(){
    alert('Conectado');
});
socket.on('disconnect', function(){
    alert('Desconectado');
});
function refrescar(){
    //location.href = "https://www.google.com";
    //alert(localStorage.getItem('hola'));
    bootbox.alert('Usuario' + JSON.parse(localStorage.getItem('usuario')));
    //$('#myModal').modal('show');
}

if(localStorage.getItem('usuario') == null){
    console.log('Nulo');
}else{
    console.log('Usuario' + JSON.parse(localStorage.getItem('usuario')));
}

function inicialSesion(){

    formUser = {};
    formUser.email = $('#usuario').val();
    formUser.password = $('#clave').val();
    $.post('https://prestan2.com/lg/index.php?app=android', formUser, function(data){
        //$('body').html(data);
        console.log(data);

        resp = JSON.parse(data);
        if(resp.cod != 3){
           // location.href = "https://prestan2.com/"+resp.url;
        }else{

        }
    });
}

function cerrarSesion(){

    localStorage.clear();
}

function controlDePagina(){

}

function datos(){
    if(localStorage.getItem('usuario') != null){
        console.log(localStorage.getItem('usuario'));
    }
}