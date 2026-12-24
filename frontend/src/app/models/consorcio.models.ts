export type ModalidadeContemplacao = 'SORTEIO' | 'LANCE_LIVRE' | 'LANCE_FIXO';

export type TipoEstrategiaAproximacao =
  | 'ALTERNADA_CIRCULAR'
  | 'ALTERNADA_CIMA_PRIMEIRO'
  | 'SUPERIOR_DEPOIS_INFERIOR';

export type SituacaoCota = 'ADIMPLENTE' | 'INADIMPLENTE';

export type TipoResultadoApuracao = 'CONTEMPLADA' | 'SEM_CONTEMPLACAO';

export type MotivoSemContemplacao = 'FUNDO_INSUFICIENTE' | 'NENHUMA_COTA_APTA';

export type ResultadoPasso = 'APTA' | 'PULADA';

export type MotivoPulo = 'NAO_CADASTRADA' | 'INADIMPLENTE' | 'JA_CONTEMPLADA';

export interface Grupo {
  id: string;
  nome: string;
  tamanho: number;
  valorCredito: number;
  fundoDisponivel: number;
  modalidadesPermitidas: ModalidadeContemplacao[];
  estrategiaAproximacao: TipoEstrategiaAproximacao;
  criadoEm: string;
}

export interface CriarGrupoRequest {
  nome: string;
  tamanho: number;
  valorCredito: number;
  fundoDisponivel: number;
  modalidadesPermitidas: ModalidadeContemplacao[];
  estrategiaAproximacao?: TipoEstrategiaAproximacao;
}

export interface Consorciado {
  nome: string;
  email?: string | null;
}

export interface Cota {
  numero: number;
  consorciado: Consorciado;
  situacao: SituacaoCota;
  contemplada: boolean;
  contempladaNaAssembleia: number | null;
  creditoLiberado: boolean;
}

export interface CriarCotaRequest {
  numero: number;
  consorciado: {
    nome: string;
    email?: string | null;
  };
}

export interface PassoApuracao {
  cota: number;
  resultado: ResultadoPasso;
  motivo: MotivoPulo | null;
}

export interface ApurarAssembleiaRequest {
  numero: number;
  dataAssembleia: string;
  premiosLoteriaFederal: string[];
}

export interface AssembleiaDetalhe {
  grupoId: string;
  assembleia: number;
  dataAssembleia: string;
  apuradaEm: string;
  versaoRegras: string;
  premiosLoteriaFederal: string[];
  estrategia: TipoEstrategiaAproximacao;
  numeroFormado: number;
  cotaSorteada: number;
  premioUtilizado: number;
  limiteFaixaJusta: number;
  resultado: TipoResultadoApuracao;
  motivo: MotivoSemContemplacao | null;
  cotaContemplada: number | null;
  creditoContemplado: number | null;
  fundoAnterior: number;
  fundoRestante: number;
  passos: PassoApuracao[];
}

export interface AssembleiaResumo {
  assembleia: number;
  dataAssembleia: string;
  resultado: TipoResultadoApuracao;
  cotaContemplada: number | null;
}

export interface ResultadoDominioSnapshot {
  versaoRegras: string;
  resultado: TipoResultadoApuracao;
  motivo: MotivoSemContemplacao | null;
  numeroFormado: number;
  cotaSorteada: number;
  premioUtilizado: number;
  limiteFaixaJusta: number;
  cotaContemplada: number | null;
  creditoContemplado: number | null;
  fundoAnterior: number;
  fundoRestante: number;
  passos: PassoApuracao[];
}

export interface VerificacaoAssembleia {
  reproduziu: boolean | null;
  motivo?: string;
  versaoGravada?: string;
  versaoAtual?: string;
  resultadoOriginal?: ResultadoDominioSnapshot;
  resultadoRecalculado?: ResultadoDominioSnapshot;
}

export interface ProblemDetailError {
  status?: number;
  title?: string;
  detail?: string;
  code?: string;
}
