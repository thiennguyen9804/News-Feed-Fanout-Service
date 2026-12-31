MATCH (author:User {id: 'seed-author'})
MERGE (mutedFollower:User {id: 'seed-muted-follower'})
MERGE (blockedFollower:User {id: 'seed-blocked-follower'})
MERGE (mutedFollower)-[:FOLLOWS]->(author)
MERGE (mutedFollower)-[:MUTES]->(author)
MERGE (blockedFollower)-[:FOLLOWS]->(author)
MERGE (author)-[:BLOCKS]->(blockedFollower);