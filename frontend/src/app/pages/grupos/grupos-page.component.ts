import { CommonModule, CurrencyPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import {
  CriarGrupoRequest,
  Grupo,
  ModalidadeContemplacao,
  TipoEstrategiaAproximacao,
} from '../../models/consorcio.models';
import { ConsorcioApiService } from '../../services/consorcio-api.service';

@Component({
  selector: 'app-grupos-page',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, CurrencyPipe],
  templateUrl: './grupos-page.component.html',
  styleUrl: './grupos-page.component.css',
})
export class GruposPageComponent implements OnInit {
  private readonly api = inject(ConsorcioApiService);

  readonly grupos = signal<Grupo[]>([]);
  readonly carregando = signal(false);
  readonly salvando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);
  readonly mostrarFormulario = signal(false);

  readonly totalFundo = computed(() =>
    this.grupos().reduce((acc, g) => acc + g.fundoDisponivel, 0)
  );
  readonly totalCapacidadeCotas = computed(() =>
    this.grupos().reduce((acc, g) => acc + g.tamanho, 0)
  );

  nome = '';
  tamanho = 10;
  valorCredito = 5000;
  fundoDisponivel = 0;
  estrategiaAproximacao: TipoEstrategiaAproximacao = 'ALTERNADA_CIRCULAR';
  modalidadeSorteio = true;
  modalidadeLanceLivre = false;
  modalidadeLanceFixo = false;

  ngOnInit(): void {
    this.carregarGrupos();
  }

  carregarGrupos(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.api.listarGrupos().subscribe({
      next: (lista) => {
        this.grupos.set(lista);
        this.carregando.set(false);
      },
      error: (err) => {
        this.erro.set(ConsorcioApiService.extrairMensagemErro(err));
        this.carregando.set(false);
      },
    });
  }

  alternarFormulario(): void {
    this.mostrarFormulario.update((v) => !v);
    this.erro.set(null);
    this.sucesso.set(null);
  }

  criarGrupo(): void {
    const modalidades: ModalidadeContemplacao[] = [];
    if (this.modalidadeSorteio) modalidades.push('SORTEIO');
    if (this.modalidadeLanceLivre) modalidades.push('LANCE_LIVRE');
    if (this.modalidadeLanceFixo) modalidades.push('LANCE_FIXO');

    const payload: CriarGrupoRequest = {
      nome: this.nome.trim(),
      tamanho: Number(this.tamanho),
      valorCredito: Number(this.valorCredito),
      fundoDisponivel: Number(this.fundoDisponivel),
      modalidadesPermitidas: modalidades,
      estrategiaAproximacao: this.estrategiaAproximacao,
    };

    this.salvando.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    this.api.criarGrupo(payload).subscribe({
      next: (criado) => {
        this.grupos.update((lista) => [...lista, criado]);
        this.sucesso.set(`Grupo "${criado.nome}" criado com sucesso.`);
        this.nome = '';
        this.mostrarFormulario.set(false);
        this.salvando.set(false);
      },
      error: (err) => {
        this.erro.set(ConsorcioApiService.extrairMensagemErro(err));
        this.salvando.set(false);
      },
    });
  }

  rotuloEstrategia(estrategia: TipoEstrategiaAproximacao): string {
    if (estrategia === 'ALTERNADA_CIRCULAR') return 'Alternada circular (dá a volta)';
    if (estrategia === 'ALTERNADA_CIMA_PRIMEIRO') return 'Alternada (cima primeiro)';
    return 'Superior depois inferior';
  }
}
