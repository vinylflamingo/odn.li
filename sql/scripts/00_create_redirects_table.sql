-- Create table for redirectModel --
CREATE TABLE IF NOT EXISTS redirects (
  id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  original_url TEXT NOT NULL,
  redirect_slug VARCHAR(10) UNIQUE NOT NULL,
  expiration TIMESTAMPTZ,
  created TIMESTAMPTZ DEFAULT NOW(),
  custom_alias BOOLEAN DEFAULT false
);
