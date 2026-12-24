import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  ApurarAssembleiaRequest,
  AssembleiaDetalhe,
  AssembleiaResumo,
  Cota,
  CriarCotaRequest,
  CriarGrupoRequest,
  Grupo,
  ProblemDetailError,
  SituacaoCota,
  VerificacaoAssembleia,
} from '../models/consorcio.models';

@Injectable({ providedIn: 'root' })
export class ConsorcioApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api';

  listarGrupos(): Observable<Grupo[]> {
    return this.http.get<Grupo[]>(`${this.baseUrl}/grupos`);
  }

  buscarGrupo(id: string): Observable<Grupo> {
    return this.http.get<Grupo>(`${this.baseUrl}/grupos/${id}`);
  }

  criarGrupo(payload: CriarGrupoRequest): Observable<Grupo> {
    return this.http.post<Grupo>(`${this.baseUrl}/grupos`, payload);
  }

  atualizarFundo(grupoId: string, fundoDisponivel: number): Observable<Grupo> {
    return this.http.patch<Grupo>(`${this.baseUrl}/grupos/${grupoId}/fundo`, {
      fundoDisponivel,
    });
  }

  listarCotas(grupoId: string): Observable<Cota[]> {
    return this.http.get<Cota[]>(`${this.baseUrl}/grupos/${grupoId}/cotas`);
  }

  criarCota(grupoId: string, payload: CriarCotaRequest): Observable<Cota> {
    return this.http.post<Cota>(`${this.baseUrl}/grupos/${grupoId}/cotas`, payload);
  }

  alterarSituacaoCota(
    grupoId: string,
    numero: number,
    situacao: SituacaoCota
  ): Observable<Cota> {
    return this.http.patch<Cota>(
      `${this.baseUrl}/grupos/${grupoId}/cotas/${numero}/situacao`,
      { situacao }
    );
  }

  apurarAssembleia(
    grupoId: string,
    payload: ApurarAssembleiaRequest
  ): Observable<AssembleiaDetalhe> {
    return this.http.post<AssembleiaDetalhe>(
      `${this.baseUrl}/grupos/${grupoId}/assembleias`,
      payload
    );
  }

  listarAssembleias(grupoId: string): Observable<AssembleiaResumo[]> {
    return this.http.get<AssembleiaResumo[]>(
      `${this.baseUrl}/grupos/${grupoId}/assembleias`
    );
  }

  buscarAssembleia(grupoId: string, numero: number): Observable<AssembleiaDetalhe> {
    return this.http.get<AssembleiaDetalhe>(
      `${this.baseUrl}/grupos/${grupoId}/assembleias/${numero}`
    );
  }

  verificarAssembleia(
    grupoId: string,
    numero: number
  ): Observable<VerificacaoAssembleia> {
    return this.http.get<VerificacaoAssembleia>(
      `${this.baseUrl}/grupos/${grupoId}/assembleias/${numero}/verificacao`
    );
  }

  static extrairMensagemErro(err: unknown): string {
    if (err instanceof HttpErrorResponse) {
      if (err.status === 0) {
        return 'Não foi possível conectar à API. Verifique se o backend está rodando em http://localhost:8080.';
      }
      const body = err.error as ProblemDetailError | null;
      if (body && (body.code || body.detail)) {
        const codigo = body.code ? `[${body.code}] ` : '';
        return `${codigo}${body.detail ?? body.title ?? 'Erro na requisição'}`;
      }
      return `Erro HTTP ${err.status}: ${err.statusText}`;
    }
    return 'Erro inesperado ao comunicar com o servidor.';
  }
}
