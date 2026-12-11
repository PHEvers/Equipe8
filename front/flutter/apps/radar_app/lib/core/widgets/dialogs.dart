import 'package:flutter/material.dart';

import '../network/api_exception.dart';
import '../theme/radar_colors.dart';
import 'radar_button.dart';

/// Aviso rápido (toast). Erros ficam vermelhos e duram mais.
abstract final class Toast {
  static void show(BuildContext context, String message, {bool error = false, String? title}) {
    final c = context.radar;
    final messenger = ScaffoldMessenger.maybeOf(context);
    if (messenger == null) return;
    // Cartão no canto superior direito, como no Figma.
    final size = MediaQuery.sizeOf(context);
    const width = 380.0;
    final narrow = size.width < width + 32;
    messenger
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          behavior: SnackBarBehavior.floating,
          dismissDirection: DismissDirection.up,
          elevation: 6,
          margin: EdgeInsets.only(
            left: narrow ? 16 : size.width - width - 16,
            right: 16,
            bottom: (size.height - 110).clamp(16.0, double.infinity),
          ),
          duration: Duration(seconds: error ? 6 : 3),
          backgroundColor: c.surface,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(10),
            side: BorderSide(color: error ? c.danger.withValues(alpha: 0.35) : c.border),
          ),
          showCloseIcon: true,
          closeIconColor: c.textMuted,
          content: Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Icon(
                error ? Icons.error_outline_rounded : Icons.check_circle_outline_rounded,
                color: error ? c.danger : c.success,
                size: 20,
              ),
              const SizedBox(width: 10),
              Expanded(
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    if (title != null)
                      Text(
                        title,
                        style: TextStyle(color: error ? c.danger : c.textPrimary, fontWeight: FontWeight.w700),
                      ),
                    Text(message, style: TextStyle(color: title != null ? c.textMuted : c.textPrimary, fontSize: 13)),
                  ],
                ),
              ),
            ],
          ),
        ),
      );
  }

  static void error(BuildContext context, Object error) {
    show(context, errorMessage(error), error: true);
  }
}

/// Pergunta de confirmação. Devolve `true` se a pessoa confirmou.
Future<bool> confirmDialog(
  BuildContext context, {
  required String title,
  required String message,
  String confirmLabel = 'Confirmar',
  bool danger = false,
}) async {
  final result = await showDialog<bool>(
    context: context,
    builder: (context) => AlertDialog(
      title: Text(title),
      content: Text(message),
      actions: [
        SecondaryButton(label: 'Cancelar', small: true, onPressed: () => Navigator.of(context).pop(false)),
        danger
            ? SecondaryButton(
                label: confirmLabel,
                small: true,
                danger: true,
                onPressed: () => Navigator.of(context).pop(true),
              )
            : PrimaryButton(label: confirmLabel, small: true, onPressed: () => Navigator.of(context).pop(true)),
      ],
    ),
  );
  return result ?? false;
}
