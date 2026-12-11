import 'dart:convert';

import '../auth/oauth.dart';

const HtmlEscape _esc = HtmlEscape();

/// Página do login social de TESTE (SOCIAL_MOCK=true, só fora de produção).
///
/// Imita a tela de escolha de conta do provedor: pede nome e e-mail e
/// devolve ao callback do Radar como se fosse o Google/Apple/Microsoft.
/// Sem JavaScript e sem recursos externos.
String mockLoginPage({
  required SocialProvider provider,
  required String state,
  String name = '',
  String email = '',
  String? error,
}) {
  final label = provider.label;
  final action = '/v1/auth/mock/${provider.name}';
  final errorHtml = error == null ? '' : '<p class="error" role="alert">${_esc.convert(error)}</p>';
  return '''<!DOCTYPE html>
<html lang="pt-BR">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="robots" content="noindex">
<title>Entrar com $label (teste) · Radar</title>
<style>
  *{box-sizing:border-box}
  body{margin:0;min-height:100vh;display:flex;flex-direction:column;align-items:center;justify-content:center;
    background:#141517;color:#ECEEF0;font-family:system-ui,-apple-system,"Segoe UI",Roboto,sans-serif;padding:24px}
  .banner{width:100%;max-width:420px;background:#F0A020;color:#1A1200;font-weight:700;font-size:13px;
    letter-spacing:.04em;text-transform:uppercase;padding:10px 14px;border-radius:8px;margin-bottom:16px;text-align:center}
  .card{width:100%;max-width:420px;background:#1E2023;border:1px solid #2F3236;border-radius:12px;padding:28px}
  .brand{font-size:12px;letter-spacing:.12em;text-transform:uppercase;color:#9AA0A6;margin:0 0 6px}
  h1{font-size:22px;margin:0 0 6px}
  .sub{color:#9AA0A6;font-size:14px;margin:0 0 22px;line-height:1.45}
  label{display:block;font-size:11px;letter-spacing:.1em;text-transform:uppercase;color:#9AA0A6;margin:14px 0 6px}
  input{width:100%;padding:12px 14px;border-radius:8px;border:1px solid #2F3236;background:#27292D;color:#ECEEF0;font-size:15px}
  input:focus{outline:2px solid #0AA5D3;outline-offset:1px;border-color:#0AA5D3}
  .actions{display:flex;gap:10px;margin-top:22px}
  button{flex:1;padding:12px 16px;border-radius:8px;font-size:14px;font-weight:700;letter-spacing:.06em;
    text-transform:uppercase;cursor:pointer;border:1px solid transparent}
  .primary{background:#0AA5D3;color:#04141A}
  .primary:hover{filter:brightness(1.08)}
  .ghost{background:transparent;color:#ECEEF0;border-color:#2F3236}
  .error{background:rgba(224,112,104,.12);border:1px solid #E07068;color:#E07068;border-radius:8px;padding:10px 12px;font-size:14px;margin:0 0 8px}
  .note{color:#9AA0A6;font-size:12px;margin-top:18px;line-height:1.5}
</style>
</head>
<body>
  <div class="banner">MODO DE TESTE — não é o $label de verdade</div>
  <main class="card">
    <p class="brand">Radar · login social simulado</p>
    <h1>Entrar com $label</h1>
    <p class="sub">Esta página só existe com <strong>SOCIAL_MOCK=true</strong> em desenvolvimento.
      Informe qualquer nome e e-mail: o Radar trata como se o $label tivesse confirmado essa conta.</p>
    $errorHtml
    <form method="post" action="$action" autocomplete="off">
      <input type="hidden" name="state" value="${_esc.convert(state)}">
      <label for="name">Nome</label>
      <input id="name" name="name" maxlength="120" value="${_esc.convert(name)}" placeholder="Maria Silva">
      <label for="email">E-mail</label>
      <input id="email" name="email" type="email" maxlength="254" required value="${_esc.convert(email)}" placeholder="maria@exemplo.com" autofocus>
      <div class="actions">
        <button class="ghost" type="submit" name="cancel" value="1" formnovalidate>Cancelar</button>
        <button class="primary" type="submit">Continuar</button>
      </div>
    </form>
    <p class="note">Nada é enviado ao $label. Em produção esta página não existe e a API não inicia com SOCIAL_MOCK ligado.</p>
  </main>
</body>
</html>''';
}
