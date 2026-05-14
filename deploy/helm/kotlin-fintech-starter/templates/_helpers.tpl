{{- define "kotlin-fintech-starter.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{- define "kotlin-fintech-starter.fullname" -}}
{{- printf "%s-%s" .Release.Name (include "kotlin-fintech-starter.name" .) | trunc 63 | trimSuffix "-" -}}
{{- end -}}
