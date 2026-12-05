
package client

import (
	"bytes"
	"context"
	"encoding/json"
	"fmt"
	"net/http"

	"dgcm/provider-agent/internal/agent"
	"dgcm/provider-agent/internal/logging"
)

type IdentityClient struct {
	baseURL string
	token   string
	regToken string
	http    *http.Client
	logger  *logging.Logger
}

func NewIdentityClient(cfg agent.Config, logger *logging.Logger) *IdentityClient {
	return &IdentityClient{
		baseURL:  cfg.IdentityBaseURL,
		token:    cfg.AgentToken,
		regToken: cfg.RegistrationToken,
		http:     &http.Client{Timeout: cfg.HTTPTimeout},
		logger:   logger,
	}
}

func (c *IdentityClient) Register(ctx context.Context, payload agent.RegistrationRequest) error {
	body, err := json.Marshal(payload)
	if err != nil {
		return err
	}
	req, err := http.NewRequestWithContext(
		ctx,
		http.MethodPost,
		c.baseURL+"/v1/agents/register",
		bytes.NewReader(body),
	)
	if err != nil {
		return err
	}
	req.Header.Set("Content-Type", "application/json")
	if c.regToken != "" {
		req.Header.Set("X-Registration-Token", c.regToken)
	} else {
		req.Header.Set("Authorization", "Bearer "+c.token)
	}

	resp, err := c.http.Do(req)
	if err != nil {
		return fmt.Errorf("register provider agent: %w", err)
	}
	defer resp.Body.Close()
	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return fmt.Errorf("registration API returned HTTP %d", resp.StatusCode)
	}
	c.logger.Info("agent_registered", "agent_id", payload.AgentID)
	return nil
}
