

import axios from 'axios'


export const http = axios.create({
    baseURL: 'http://localhost:8080',
})


export async function getData(url, config) {
    const { data: body } = await http.get(url, config)
    if (body.code !== 0) {
        throw new Error(body.message || 'request failed')
    }
    return body.data
}


async function send(method, url, payload) {
    const { data: body } = await http[method](url, payload)
    if (body.code !== 0) {

        throw new Error(body.message || 'request failed')

    }
    return body.data

}


export const postData = (url, payload) => send('post', url, payload)

export const putData  = (url, payload) => send('put',  url, payload)

export const deleteData = (url) => send('delete', url, null)




export const API_BASE = 'http://localhost:8080'