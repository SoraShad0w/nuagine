/* Décale seulement l'heure du jour d'un programme (DECALAGE, en secondes), pour essayer le passage de minuit. Les durées ne changent pas. */
#define _GNU_SOURCE
#include <dlfcn.h>
#include <stdlib.h>
#include <sys/time.h>
#include <time.h>
static long d(void) { static long v; static int lu; if (!lu) { const char *e = getenv("DECALAGE"); v = e ? atol(e) : 0; lu = 1; } return v; }
int clock_gettime(clockid_t c, struct timespec *t) { static int (*f)(clockid_t, struct timespec *); if (!f) f = dlsym(RTLD_NEXT, "clock_gettime"); int r = f(c, t); if (!r && (c == CLOCK_REALTIME || c == CLOCK_REALTIME_COARSE)) t->tv_sec += d(); return r; }
int gettimeofday(struct timeval *restrict t, void *restrict z) { struct timespec s; int r = clock_gettime(CLOCK_REALTIME, &s); if (t) { t->tv_sec = s.tv_sec; t->tv_usec = s.tv_nsec / 1000; } (void) z; return r; }
time_t time(time_t *t) { struct timespec s; clock_gettime(CLOCK_REALTIME, &s); if (t) *t = s.tv_sec; return s.tv_sec; }
