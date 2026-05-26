import './assets/styles.css';
import 'primeicons/primeicons.css';
import { createApp } from 'vue'
import App from './App.vue'
import { PrimeVue } from '@primevue/core';
import Aura from '@primeuix/themes/aura';

const app = createApp(App);
app.use(PrimeVue, {
  theme: {
    preset: Aura
  }
});
app.mount('#app');
