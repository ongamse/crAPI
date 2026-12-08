{{/*
Name of the Secret holding credentials. Either a pre-existing Secret supplied
by the operator (credentials.existingSecret) or the one rendered by
templates/credentials/secret.yaml from install-time values.
*/}}
{{- define "crapi.credentialsSecretName" -}}
{{- default "crapi-credentials" .Values.credentials.existingSecret -}}
{{- end -}}
