{{/*
Expand the chart name.
*/}}
{{- define "dynamic-gpu-marketplace.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{/*
Create a release-aware resource name.
*/}}
{{- define "dynamic-gpu-marketplace.fullname" -}}
{{- if .Values.fullnameOverride -}}
{{- .Values.fullnameOverride | trunc 63 | trimSuffix "-" -}}
{{- else -}}
{{- $name := default .Chart.Name .Values.nameOverride -}}
{{- if contains $name .Release.Name -}}
{{- .Release.Name | trunc 63 | trimSuffix "-" -}}
{{- else -}}
{{- printf "%s-%s" .Release.Name $name | trunc 63 | trimSuffix "-" -}}
{{- end -}}
{{- end -}}
{{- end -}}

{{/*
Create chart labels.
*/}}
{{- define "dynamic-gpu-marketplace.chart" -}}
{{- printf "%s-%s" .Chart.Name .Chart.Version | replace "+" "_" | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{/*
Common labels.
*/}}
{{- define "dynamic-gpu-marketplace.labels" -}}
helm.sh/chart: {{ include "dynamic-gpu-marketplace.chart" . }}
app.kubernetes.io/name: {{ include "dynamic-gpu-marketplace.name" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
app.kubernetes.io/part-of: dynamic-gpu-marketplace
{{- end -}}

{{/*
Selector labels.
*/}}
{{- define "dynamic-gpu-marketplace.selectorLabels" -}}
app.kubernetes.io/name: {{ include "dynamic-gpu-marketplace.name" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
{{- end -}}

{{/*
Service account name.
*/}}
{{- define "dynamic-gpu-marketplace.serviceAccountName" -}}
{{- if .Values.serviceAccount.create -}}
{{- default (include "dynamic-gpu-marketplace.fullname" .) .Values.serviceAccount.name -}}
{{- else -}}
{{- default "default" .Values.serviceAccount.name -}}
{{- end -}}
{{- end -}}