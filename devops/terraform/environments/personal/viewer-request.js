function handler(event) {
  var request = event.request;
  var path = request.uri;

  if (path === '/flutter' || path === '/flutter/') {
    request.uri = '/flutter/index.html';
  }

  if (path === '/gmud' || path === '/gmud/' ||
      (path.startsWith('/gmud/') && !path.split('/').pop().includes('.'))) {
    request.uri = '/gmud/index.html';
  }

  return request;
}
