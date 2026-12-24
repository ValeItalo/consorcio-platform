import { HttpErrorResponse } from '@angular/common/http';
import { ConsorcioApiService } from './consorcio-api.service';

describe('ConsorcioApiService.extrairMensagemErro', () => {
  it('deve formatar ProblemDetail com code e detail', () => {
    const err = new HttpErrorResponse({
      status: 409,
      error: {
        code: 'COTA_DUPLICADA',
        detail: 'Já existe cota número 300 no grupo',
      },
    });

    const msg = ConsorcioApiService.extrairMensagemErro(err);
    expect(msg).toBe('[COTA_DUPLICADA] Já existe cota número 300 no grupo');
  });

  it('deve orientar quando a API está inacessível (status 0)', () => {
    const err = new HttpErrorResponse({ status: 0 });
    const msg = ConsorcioApiService.extrairMensagemErro(err);
    expect(msg).toContain('http://localhost:8080');
  });
});
