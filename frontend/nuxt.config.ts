// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  compatibilityDate: '2026-06-22',
  devtools: { enabled: true },
  css: [
    '@picocss/pico/css/pico.min.css',
    '~/assets/css/main.css',
  ],
  modules: [],
  app: {
    pageTransition: { name: 'page', mode: 'out-in' },
  },
})
