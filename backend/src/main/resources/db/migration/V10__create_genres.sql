-- A genre is a group of charts. A chart can belong to several genres.
-- Run manually on Railway Postgres before the MCP server is switched on. Nothing else reads the tables.
BEGIN;

CREATE TABLE GENRE (
    _id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    NAME TEXT NOT NULL UNIQUE
);

-- FIRST_DATE: the chart counts for the genre from this day on. Empty means always.
CREATE TABLE CHART_GENRE (
    CHART_ID BIGINT NOT NULL REFERENCES CHART(_id),
    GENRE_ID BIGINT NOT NULL REFERENCES GENRE(_id),
    FIRST_DATE DATE,
    PRIMARY KEY (GENRE_ID, CHART_ID)
);

-- The chart Hip-Hop also covers soul and R&B. It counts as hip-hop since there is a chart for rap.
CREATE TEMP TABLE NEW_LINK (GENRE TEXT, CHART TEXT, FIRST_DATE DATE) ON COMMIT DROP;
INSERT INTO NEW_LINK VALUES
    ('Rock', 'Mainstream Rock', NULL), ('Rock', 'Rock', NULL), ('Rock', 'Hard Rock', NULL), ('Rock', 'Alternative', NULL),
    ('Alternative', 'Alternative', NULL),
    ('Pop', 'Pop', NULL),
    ('Hip-Hop', 'Hip-Hop', '1989-03-11'), ('Hip-Hop', 'Rap', NULL), ('Hip-Hop', 'Rhytmic', NULL),
    ('R&B', 'R&B', NULL), ('R&B', 'Hip-Hop', NULL),
    ('Dance', 'Club', NULL), ('Dance', 'Dance Airplay', NULL), ('Dance', 'Electronic', NULL),
    ('Country', 'Country', NULL),
    ('Latin', 'Latin', NULL),
    ('Christian', 'Christian', NULL), ('Christian', 'Gospel', NULL);

INSERT INTO GENRE (NAME) SELECT DISTINCT GENRE FROM NEW_LINK ORDER BY GENRE;

-- An unknown chart name stops the script, because CHART_ID cannot be empty.
INSERT INTO CHART_GENRE (CHART_ID, GENRE_ID, FIRST_DATE)
SELECT CHART._id, GENRE._id, NEW_LINK.FIRST_DATE
FROM NEW_LINK
JOIN GENRE ON GENRE.NAME = NEW_LINK.GENRE
LEFT JOIN CHART ON CHART.NAME = NEW_LINK.CHART;

COMMIT;
