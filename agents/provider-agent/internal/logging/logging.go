
package logging

import (
	"encoding/json"
	"fmt"
	"os"
	"strings"
	"sync"
	"time"
)

type Logger struct {
	service string
	mu      sync.Mutex
}

func New(service string) *Logger {
	return &Logger{service: service}
}

func (l *Logger) Debug(message string, fields ...any) {
	l.write("DEBUG", message, fields...)
}

func (l *Logger) Info(message string, fields ...any) {
	l.write("INFO", message, fields...)
}

func (l *Logger) Warn(message string, fields ...any) {
	l.write("WARN", message, fields...)
}

func (l *Logger) Error(message string, fields ...any) {
	l.write("ERROR", message, fields...)
}

func (l *Logger) write(level, message string, fields ...any) {
	record := map[string]any{
		"timestamp": time.Now().UTC().Format(time.RFC3339Nano),
		"level":     level,
		"service":   l.service,
		"message":   message,
	}
	for i := 0; i+1 < len(fields); i += 2 {
		key, ok := fields[i].(string)
		if !ok || key == "" {
			continue
		}
		if isSensitiveKey(key) {
			record[key] = "[REDACTED]"
			continue
		}
		record[key] = fields[i+1]
	}

	encoded, err := json.Marshal(record)
	if err != nil {
		encoded = []byte(fmt.Sprintf(
			`{"timestamp":%q,"level":%q,"service":%q,"message":%q}`,
			time.Now().UTC().Format(time.RFC3339Nano),
			level,
			l.service,
			message,
		))
	}

	l.mu.Lock()
	defer l.mu.Unlock()
	_, _ = os.Stdout.Write(append(encoded, '\n'))
}

func isSensitiveKey(key string) bool {
	key = strings.ToLower(strings.ReplaceAll(key, "-", "_"))
	for _, fragment := range []string{
		"password", "token", "secret", "authorization",
		"credential", "private_key", "access_key",
	} {
		if strings.Contains(key, fragment) {
			return true
		}
	}
	return false
}
