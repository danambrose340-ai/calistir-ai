# Retention

The relay stores opaque IDs and ciphertext; it keeps no IP address and no
server timestamps. Local caches purge at 24 h, media on demand. Retention
counter (queued relay blobs) must read zero after a successful sync.
