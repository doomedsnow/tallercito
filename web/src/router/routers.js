import {createRouter, createWebHashHistory} from "vue-router";
import Layout from '../layout/index'
import Home from '../views/Home'

export const routerMap = [
    {
        path: '/',
        redirect: '/home'
    },
    {
        path: '/login',
        name: 'login',
        component: () => import('../login')
    },
    {
        path: '/401',
        name: '401',
        component: () => import('../views/error/401')
    },
    {
        path: '/404',
        name: '404',
        component: () => import('../views/error/404')
    },
    {
        path: '/Layout',
        name: 'Layout',
        component: Layout,
        children: [
            {
                path: '/home',
                name: 'Inicio',
                component: Home
            },
            {
                path: '/paralelos',
                name: 'gestion de paralelos',
                component: () => import('../views/paralelos2')
            },
            {
                path: '/materias',
                name: 'gestion materias',
                component: () => import('../views/materias2')
            },
            {
                path: '/niveles',
                name: 'gestion niveles',
                component: () => import('../views/niveles')
            },
            {
                path: '/asignaciones',
                name: 'gestion asignar materias-profesor',
                component: () => import('../views/asignaciones')
            },
            {
                path: '/inscripciones',
                name: 'gestion inscripcion de alumnos-materias',
                component: () => import('../views/inscripciones')
            }
        ]
    }
]

//  crear ruta
const routers = createRouter({
    history: createWebHashHistory(),
    routes: routerMap
})

export default routers
