import 'package:mailer/mailer.dart' as pkg;
import 'package:mailer/smtp_server.dart';

import '../config.dart';

/// Envio de e-mail. Em desenvolvimento, sem SMTP, o texto sai no console.
abstract class Mailer {
  Future<void> send({required String to, required String subject, required String text});
}

class ConsoleMailer implements Mailer {
  ConsoleMailer({this.showBody = true, void Function(String)? log}) : _log = log ?? print;

  /// Em produção sem SMTP o conteúdo (códigos, links) não deve ir para o log.
  final bool showBody;
  final void Function(String) _log;

  /// Para testes: tudo que "foi enviado".
  final List<SentMail> outbox = [];

  @override
  Future<void> send({required String to, required String subject, required String text}) async {
    outbox.add(SentMail(to, subject, text));
    if (showBody) {
      _log('[e-mail de desenvolvimento] para: $to | assunto: $subject\n$text');
    } else {
      _log('[e-mail] não enviado (SMTP não configurado): $subject → $to');
    }
  }
}

class SentMail {
  SentMail(this.to, this.subject, this.text);

  final String to;
  final String subject;
  final String text;
}

class SmtpMailer implements Mailer {
  SmtpMailer(this._server, this._from);

  final SmtpServer _server;
  final String _from;

  @override
  Future<void> send({required String to, required String subject, required String text}) async {
    final message = pkg.Message()
      ..from = pkg.Address(_from, 'Radar')
      ..recipients.add(to)
      ..subject = subject
      ..text = text;
    await pkg.send(message, _server);
  }
}

Mailer createMailer(AppConfig config) {
  final host = config.smtpHost;
  if (host == null) return ConsoleMailer(showBody: !config.isProduction);
  final server = SmtpServer(
    host,
    port: config.smtpPort,
    username: config.smtpUser,
    password: config.smtpPassword,
    ssl: config.smtpSecure,
  );
  return SmtpMailer(server, config.mailFrom);
}
