package com.example.juegosasvr

sealed class  Screen(val route: String){
    object  Home : Screen("Home")
    object Buscaminas : Screen("Buscaminas")
    object EncuentraTopo : Screen("Encruenta el Topo")
}