"""Panne d'écriture : tient la base de Nuagine verrouillée. python3 pannes.py donnees.db secondes"""
import sqlite3, sys, time
b = sqlite3.connect(sys.argv[1], timeout=10, isolation_level=None); b.execute('BEGIN IMMEDIATE'); print('verrou', flush=True); time.sleep(float(sys.argv[2])); b.execute('ROLLBACK')
