import {describe,it,expect,beforeEach} from 'vitest';import {api} from './api';
describe('API client',()=>{beforeEach(()=>localStorage.clear());it('adds bearer token to requests',async()=>{localStorage.setItem('s2c_token','abc');const config=await api.interceptors.request.handlers[0].fulfilled({headers:{}});expect(config.headers.Authorization).toBe('Bearer abc')})});
