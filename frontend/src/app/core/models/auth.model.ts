export interface LoginRequest {
  username: string;
  password: string;
}

export type AuthStage = 'MFA_SETUP_REQUIRED' | 'MFA_REQUIRED' | 'AUTHENTICATED';

export interface LoginResponse {
  stage: AuthStage;
  challengeToken?: string;
  totpSecret?: string;
  otpauthUri?: string;
  accessToken?: string;
  refreshToken?: string;
  tokenType?: string;
  expiresIn?: number;
  username?: string;
  role?: string;
  roles?: string[];
  permissoes?: string[];
}

export interface MfaVerificationRequest {
  challengeToken: string;
  code: string;
}

export interface RefreshTokenRequest {
  refreshToken: string;
}

export interface JwtPayload {
  sub?: string;
  role?: string;
  roles?: string[];
  tokenType?: string;
  exp?: number;
  iat?: number;
}

export interface AuthUser {
  id: string;
  username: string;
  email: string;
  fullName: string;
  cargoFuncao?: string | null;
  mfaEnabled: boolean;
  enabled: boolean;
  roles: string[];
  permissoes: string[];
}

export type AuthStatus =
  | 'unauthenticated'
  | 'authenticating'
  | 'mfa-pending'
  | 'authenticated'
  | 'error';
