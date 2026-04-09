SELECT 
  p.full_name, 
  b.season_year, 
  SUM(b.runs) AS total_runs
FROM player_season_batting b 
JOIN person p ON b.person_id = p.person_id 
WHERE p.full_name = 'V Kohli' 
GROUP BY p.full_name, b.season_year;