#!/bin/bash
D=$(cd "$(dirname "$0")" && pwd); cd $D/srv; echo stop > in; p=$(cat pid); for i in $(seq 200); do kill -0 $p 2>/dev/null || break; sleep .3; done; cp srv.log ../journaux/$1.log
echo "$1 : erreurs/avertissements"; sed 's/\x1b\[[0-9;]*m//g' srv.log | grep -E "ERROR|WARN|xception" | cut -c1-220 | sort | uniq -c | sort -rn | head -20
