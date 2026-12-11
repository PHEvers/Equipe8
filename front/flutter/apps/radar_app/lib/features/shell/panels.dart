import 'package:flutter/material.dart';

import '../../core/theme/radar_colors.dart';

/// Abre um painel flutuante no canto superior direito (sino, perfil).
Future<T?> showTopRightPanel<T>(
  BuildContext context, {
  required String label,
  required WidgetBuilder builder,
  double width = 380,
}) {
  return showGeneralDialog<T>(
    context: context,
    barrierDismissible: true,
    barrierLabel: label,
    barrierColor: Colors.black26,
    transitionDuration: const Duration(milliseconds: 120),
    pageBuilder: (dialogContext, _, _) {
      final c = dialogContext.radar;
      final size = MediaQuery.sizeOf(dialogContext);
      return SafeArea(
        child: Align(
          alignment: Alignment.topRight,
          child: Padding(
            padding: const EdgeInsets.fromLTRB(12, 60, 12, 12),
            child: Material(
              color: c.surface,
              elevation: 8,
              borderRadius: BorderRadius.circular(14),
              clipBehavior: Clip.antiAlias,
              child: ConstrainedBox(
                constraints: BoxConstraints(
                  maxWidth: width,
                  maxHeight: size.height - 90,
                ),
                child: SizedBox(width: width, child: builder(dialogContext)),
              ),
            ),
          ),
        ),
      );
    },
  );
}
