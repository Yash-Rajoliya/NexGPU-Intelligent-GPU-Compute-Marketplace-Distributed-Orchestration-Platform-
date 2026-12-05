package security

import (
	"crypto/sha256"
	"crypto/x509"
	"encoding/hex"
	"errors"
	"time"
)

type CertStatus struct {
	Subject     string    `json:"subject"`
	Fingerprint string    `json:"fingerprint"`
	NotBefore   time.Time `json:"not_before"`
	NotAfter    time.Time `json:"not_after"`
	Valid       bool      `json:"valid"`
}

func InspectCertificate(der []byte, now time.Time) (CertStatus, error) {
	if len(der) == 0 {
		return CertStatus{}, errors.New("empty certificate bytes")
	}
	cert, err := x509.ParseCertificate(der)
	if err != nil {
		return CertStatus{}, err
	}
	sum := sha256.Sum256(cert.Raw)
	valid := !now.Before(cert.NotBefore) && !now.After(cert.NotAfter)
	return CertStatus{
		Subject:     cert.Subject.CommonName,
		Fingerprint: hex.EncodeToString(sum[:]),
		NotBefore:   cert.NotBefore.UTC(),
		NotAfter:    cert.NotAfter.UTC(),
		Valid:       valid,
	}, nil
}