{{/* Name of the Secret holding the generated/supplied credentials. */}}
{{- define "crapi.credentialsSecretName" -}}
{{- default .Values.credentialsSecret.name .Values.credentialsSecret.existingSecret -}}
{{- end -}}

{{/* secretKeyRef env entry: crapi.secretEnv (list "ENV_NAME" "SECRET_KEY" $) */}}
{{- define "crapi.secretEnv" -}}
- name: {{ index . 0 }}
  valueFrom:
    secretKeyRef:
      name: {{ include "crapi.credentialsSecretName" (index . 2) }}
      key: {{ index . 1 }}
{{- end -}}
