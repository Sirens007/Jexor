import axios from 'axios'

//不同的功能，通过axios请求的是不同接口的地址
//127.0.0.1:19090
const service = axios.create({
  baseURL: "/api",
    timeout: 5000,
})

export default service