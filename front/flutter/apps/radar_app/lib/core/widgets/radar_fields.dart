import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:radar_core/radar_core.dart';

import '../theme/radar_colors.dart';

/// Campo de texto padrão: rótulo acima, borda fina, mensagem de erro abaixo.
class RadarTextField extends StatelessWidget {
  const RadarTextField({
    super.key,
    required this.label,
    this.controller,
    this.hint,
    this.obscureText = false,
    this.keyboardType,
    this.textInputAction,
    this.onSubmitted,
    this.onChanged,
    this.autofocus = false,
    this.prefixIcon,
    this.suffix,
    this.enabled = true,
    this.errorText,
    this.maxLines = 1,
    this.autofillHints,
    this.helper,
    this.maxLength,
    this.labelTrailing,
    this.caps = false,
    this.inputFormatters,
  });

  final String label;

  /// Máscaras/filtros de digitação (ex.: [BrPhoneInputFormatter]).
  final List<TextInputFormatter>? inputFormatters;

  /// Widget à direita do rótulo (ex.: "Esqueci minha senha").
  final Widget? labelTrailing;

  /// Estilo das telas de entrada do Figma: rótulo em CAIXA ALTA e campo cinza.
  final bool caps;
  final TextEditingController? controller;
  final String? hint;
  final bool obscureText;
  final TextInputType? keyboardType;
  final TextInputAction? textInputAction;
  final ValueChanged<String>? onSubmitted;
  final ValueChanged<String>? onChanged;
  final bool autofocus;
  final IconData? prefixIcon;
  final Widget? suffix;
  final bool enabled;
  final String? errorText;
  final int maxLines;
  final Iterable<String>? autofillHints;
  final String? helper;
  final int? maxLength;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    OutlineInputBorder border(Color color) => OutlineInputBorder(
      borderRadius: BorderRadius.circular(10),
      borderSide: BorderSide(color: color),
    );
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          children: [
            Expanded(
              child: Text(
                caps ? label.toUpperCase() : label,
                style: caps
                    ? TextStyle(fontSize: 12, fontWeight: FontWeight.w700, letterSpacing: 0.8, color: c.textMuted)
                    : Theme.of(context).textTheme.labelLarge?.copyWith(fontWeight: FontWeight.w600),
              ),
            ),
            ?labelTrailing,
          ],
        ),
        const SizedBox(height: 6),
        Semantics(
          label: label,
          textField: true,
          child: TextField(
            controller: controller,
            obscureText: obscureText,
            keyboardType: keyboardType,
            textInputAction: textInputAction,
            onSubmitted: onSubmitted,
            onChanged: onChanged,
            autofocus: autofocus,
            enabled: enabled,
            maxLines: obscureText ? 1 : maxLines,
            maxLength: maxLength,
            autofillHints: autofillHints,
            inputFormatters: inputFormatters,
            decoration: InputDecoration(
              hintText: hint,
              helperText: helper,
              errorText: errorText,
              counterText: '',
              isDense: true,
              filled: true,
              fillColor: caps ? c.surfaceRaised : c.surface,
              prefixIcon: prefixIcon == null ? null : Icon(prefixIcon, size: 20),
              suffixIcon: suffix,
              contentPadding: const EdgeInsets.symmetric(horizontal: 14, vertical: 14),
              border: border(c.border),
              enabledBorder: border(c.border),
              focusedBorder: border(c.accent),
              errorBorder: border(c.danger),
              focusedErrorBorder: border(c.danger),
            ),
          ),
        ),
      ],
    );
  }
}

/// Máscara de telefone brasileiro enquanto a pessoa digita:
/// `(47) 99999-0000` (celular) ou `(47) 3333-0000` (fixo).
///
/// Aceita colar `+55 ...`: o código do país é descartado. A validação final
/// é `normalizeBrPhone` (a mesma da API).
class BrPhoneInputFormatter extends TextInputFormatter {
  const BrPhoneInputFormatter();

  /// Formata um texto qualquer (só os dígitos contam).
  static String mask(String text) {
    var d = text.replaceAll(RegExp(r'[^0-9]'), '');
    if ((text.trimLeft().startsWith('+') || d.length > 11) && d.startsWith('55')) d = d.substring(2);
    if (d.length > 11) d = d.substring(0, 11);
    if (d.isEmpty) return '';
    if (d.length <= 2) return '($d';
    final ddd = d.substring(0, 2);
    final rest = d.substring(2);
    if (rest.length <= 4) return '($ddd) $rest';
    // 9 dígitos (celular) usa 5+4; até 8 dígitos, 4+4.
    final split = rest.length == 9 ? 5 : 4;
    return '($ddd) ${rest.substring(0, split)}-${rest.substring(split)}';
  }

  @override
  TextEditingValue formatEditUpdate(TextEditingValue oldValue, TextEditingValue newValue) {
    // Apagando um caractere de formatação: deixa o texto como está para
    // não "travar" o backspace.
    if (newValue.text.length < oldValue.text.length &&
        newValue.text.replaceAll(RegExp(r'[^0-9]'), '') == oldValue.text.replaceAll(RegExp(r'[^0-9]'), '')) {
      final digits = newValue.text.replaceAll(RegExp(r'[^0-9]'), '');
      final shorter = digits.isEmpty ? '' : digits.substring(0, digits.length - 1);
      final text = mask(shorter);
      return TextEditingValue(text: text, selection: TextSelection.collapsed(offset: text.length));
    }
    final text = mask(newValue.text);
    return TextEditingValue(text: text, selection: TextSelection.collapsed(offset: text.length));
  }
}

/// Campo de senha com botão de mostrar/ocultar.
class PasswordField extends StatefulWidget {
  const PasswordField({
    super.key,
    required this.label,
    this.controller,
    this.hint,
    this.textInputAction,
    this.onSubmitted,
    this.onChanged,
    this.autofocus = false,
    this.errorText,
    this.newPassword = false,
    this.labelTrailing,
    this.caps = false,
  });

  final String label;
  final Widget? labelTrailing;
  final bool caps;
  final TextEditingController? controller;
  final String? hint;
  final TextInputAction? textInputAction;
  final ValueChanged<String>? onSubmitted;
  final ValueChanged<String>? onChanged;
  final bool autofocus;
  final String? errorText;
  final bool newPassword;

  @override
  State<PasswordField> createState() => _PasswordFieldState();
}

class _PasswordFieldState extends State<PasswordField> {
  bool _visible = false;

  @override
  Widget build(BuildContext context) {
    return RadarTextField(
      label: widget.label,
      labelTrailing: widget.labelTrailing,
      caps: widget.caps,
      controller: widget.controller,
      hint: widget.hint,
      obscureText: !_visible,
      textInputAction: widget.textInputAction,
      onSubmitted: widget.onSubmitted,
      onChanged: widget.onChanged,
      autofocus: widget.autofocus,
      errorText: widget.errorText,
      prefixIcon: Icons.lock_outline_rounded,
      autofillHints: [widget.newPassword ? AutofillHints.newPassword : AutofillHints.password],
      suffix: IconButton(
        tooltip: _visible ? 'Ocultar senha' : 'Mostrar senha',
        icon: Icon(_visible ? Icons.visibility_off_outlined : Icons.visibility_outlined, size: 20),
        onPressed: () => setState(() => _visible = !_visible),
      ),
    );
  }
}

/// Campo de código com uma caixa por dígito (6 por padrão).
class CodeInput extends StatefulWidget {
  const CodeInput({
    super.key,
    required this.onChanged,
    this.onCompleted,
    this.length = 6,
    this.hasError = false,
    this.enabled = true,
  });

  final int length;
  final ValueChanged<String> onChanged;
  final ValueChanged<String>? onCompleted;
  final bool hasError;
  final bool enabled;

  @override
  State<CodeInput> createState() => _CodeInputState();
}

class _CodeInputState extends State<CodeInput> {
  final _controller = TextEditingController();
  final _focus = FocusNode();

  @override
  void initState() {
    super.initState();
    _controller.addListener(() => setState(() {}));
  }

  @override
  void dispose() {
    _controller.dispose();
    _focus.dispose();
    super.dispose();
  }

  void _changed(String value) {
    widget.onChanged(value);
    if (value.length == widget.length) widget.onCompleted?.call(value);
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final text = _controller.text;
    return Semantics(
      label: 'Código de ${widget.length} dígitos',
      textField: true,
      child: GestureDetector(
        behavior: HitTestBehavior.opaque,
        onTap: widget.enabled ? _focus.requestFocus : null,
        child: Stack(
          children: [
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                for (var i = 0; i < widget.length; i++)
                  Container(
                    width: 48,
                    height: 56,
                    alignment: Alignment.center,
                    decoration: BoxDecoration(
                      color: c.surface,
                      borderRadius: BorderRadius.circular(10),
                      border: Border.all(
                        color: widget.hasError ? c.danger : (i == text.length && _focus.hasFocus ? c.accent : c.border),
                        width: i == text.length && _focus.hasFocus ? 2 : 1,
                      ),
                    ),
                    child: Text(
                      i < text.length ? text[i] : '',
                      style: Theme.of(context).textTheme.headlineSmall?.copyWith(fontWeight: FontWeight.w700),
                    ),
                  ),
              ],
            ),
            Positioned.fill(
              child: Opacity(
                opacity: 0,
                child: TextField(
                  controller: _controller,
                  focusNode: _focus,
                  autofocus: true,
                  enabled: widget.enabled,
                  keyboardType: TextInputType.number,
                  inputFormatters: [
                    FilteringTextInputFormatter.digitsOnly,
                    LengthLimitingTextInputFormatter(widget.length),
                  ],
                  enableInteractiveSelection: false,
                  showCursor: false,
                  onChanged: _changed,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

/// Barra de força + checklist das 4 regras (tela "Crie uma nova senha").
class PasswordStrengthMeter extends StatelessWidget {
  const PasswordStrengthMeter({super.key, required this.password});

  final String password;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final check = PasswordPolicy.check(password);
    final strength = password.isEmpty ? null : check.strength;
    final (label, color, filled) = switch (strength) {
      null => ('', c.border, 0),
      PasswordStrength.weak => ('Fraca', c.danger, 1),
      PasswordStrength.medium => ('Média', c.warning, 2),
      PasswordStrength.strong => ('Forte', c.success, 3),
    };
    Widget rule(String text, bool ok) => Padding(
      padding: const EdgeInsets.only(top: 6),
      child: Row(
        children: [
          Icon(
            ok ? Icons.check_circle_rounded : Icons.radio_button_unchecked,
            size: 16,
            color: ok ? c.success : c.textMuted,
          ),
          const SizedBox(width: 8),
          Text(text, style: TextStyle(fontSize: 13, color: ok ? c.textPrimary : c.textMuted)),
        ],
      ),
    );
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          children: [
            for (var i = 0; i < 3; i++) ...[
              Expanded(
                child: Container(
                  height: 5,
                  decoration: BoxDecoration(
                    color: i < filled ? color : c.border,
                    borderRadius: BorderRadius.circular(3),
                  ),
                ),
              ),
              if (i < 2) const SizedBox(width: 4),
            ],
            const SizedBox(width: 10),
            SizedBox(
              width: 44,
              child: Text(
                label,
                style: TextStyle(fontSize: 12, color: color, fontWeight: FontWeight.w600),
              ),
            ),
          ],
        ),
        rule('Pelo menos ${PasswordPolicy.minLength} caracteres', check.hasMinLength),
        rule('Uma letra maiúscula', check.hasUppercase),
        rule('Um número', check.hasDigit),
        rule('Um caractere especial', check.hasSpecial),
      ],
    );
  }
}
