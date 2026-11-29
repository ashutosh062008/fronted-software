// toast.service.js
angular.module('pmpApp')
.service('ToastService', ['$timeout', function($timeout) {
  var self = this;
  this.toasts = [];

  this.show = function(type, message, duration) {
    var toast = {
      id: Date.now() + Math.random(),
      type: type || 'info',
      message: message
    };
    self.toasts.push(toast);

    $timeout(function() {
      self.remove(toast);
    }, duration || 4000);
  };

  this.success = function(msg) { self.show('success', msg); };
  this.error   = function(msg) { self.show('error', msg, 6000); };
  this.warning = function(msg) { self.show('warning', msg); };
  this.info    = function(msg) { self.show('info', msg); };

  this.remove = function(toast) {
    var idx = self.toasts.indexOf(toast);
    if (idx !== -1) {
      self.toasts.splice(idx, 1);
    }
  };
}]);
