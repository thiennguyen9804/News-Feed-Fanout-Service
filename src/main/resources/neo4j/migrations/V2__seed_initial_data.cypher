MERGE (author:User {id: 'seed-author'});
MERGE (follower:User {id: 'seed-follower'});
MERGE (follower)-[:FOLLOWS]->(author);