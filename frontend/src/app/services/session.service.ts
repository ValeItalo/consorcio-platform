import { Injectable } from '@angular/core';

const STORAGE_KEY = 'consorcio_session_id';

@Injectable({ providedIn: 'root' })
export class SessionService {
  obterOuCriarSessao(): string {
    try {
      const existente = localStorage.getItem(STORAGE_KEY);
      if (existente && /^[a-zA-Z0-9_-]{1,64}$/.test(existente)) {
        return existente;
      }
      const nova = this.gerarId();
      localStorage.setItem(STORAGE_KEY, nova);
      return nova;
    } catch {
      return this.gerarId();
    }
  }

  reiniciarSessao(): string {
    const nova = this.gerarId();
    try {
      localStorage.setItem(STORAGE_KEY, nova);
    } catch {
      // storage indisponível
    }
    return nova;
  }

  private gerarId(): string {
    if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
      return crypto.randomUUID();
    }
    return 'sess_' + Math.random().toString(36).slice(2) + Date.now().toString(36);
  }
}
