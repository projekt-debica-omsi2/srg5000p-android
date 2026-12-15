/* rgshim - nakladka LD_PRELOAD dla autokomputer w maszynie wirtualnej.
 * Oryginal robi na porcie: ioctl(TIOCSRS485=0x542F) oraz petle
 *   do { ioctl(fd, TIOCSERGETLSR=0x5459, &lsr); } while (!(lsr & 1));
 * Na wirtualnym porcie (pty) ioctl zwraca blad, lsr zostaje 0 i program wisi.
 * Nakladka tylko dla tych dwoch ioctl-i zwraca sukces (TEMT=1). Nic nie wysyla. */
#define _GNU_SOURCE
#include <dlfcn.h>
#include <stdarg.h>
#include <errno.h>
#include <stdio.h>
#include <sys/ioctl.h>
#define RG_TIOCSRS485    0x542F
#define RG_TIOCSERGETLSR 0x5459
int ioctl(int fd, unsigned long req, ...)
{
    static int (*real)(int, unsigned long, ...);
    va_list ap; void *arg;
    if (!real) real = (int (*)(int, unsigned long, ...))dlsym(RTLD_NEXT, "ioctl");
    va_start(ap, req); arg = va_arg(ap, void *); va_end(ap);
    int r = real(fd, req, arg);
    if (r != 0 && req == RG_TIOCSERGETLSR && arg) { *(unsigned int *)arg = 1; return 0; }
    if (r != 0 && req == RG_TIOCSRS485) return 0;
    return r;
}
