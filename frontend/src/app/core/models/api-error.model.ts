/**
 * Representa o contrato padrão de erro retornado pelo GlobalExceptionHandler do GMUD (`ErroResponseDto`).
 */
export interface ApiError {
  status: number;
  erro: string;
  mensagem: string;
  dataHora: string;
  endpointMissing?: boolean;
}
