// login.ctrl.js
angular.module('pmpApp')
.controller('LoginCtrl', ['$scope', 'ApiService', 'AuthService', 'ToastService',
function($scope, ApiService, AuthService, ToastService) {
  if (AuthService.isLoggedIn()) {
    AuthService.redirectToHome();
    return;
  }

  $scope.creds = { username: '', password: '' };
  $scope.showPassword = false;
  $scope.loading = false;
  $scope.error = '';

  $scope.toggleShowPassword = function() {
    $scope.showPassword = !$scope.showPassword;
  };

  $scope.fillDemo = function(username, password) {
    $scope.creds.username = username;
    $scope.creds.password = password;
    $scope.login();
  };

  $scope.login = function() {
    $scope.error = '';

    var user = ($scope.creds.username || '').trim();
    var pass = ($scope.creds.password || '').trim();

    if (!user) {
      $scope.error = 'Please enter your email or roll number.';
      return;
    }
    if (!pass) {
      $scope.error = 'Please enter your password.';
      return;
    }

    $scope.loading = true;

    ApiService.login({ username: user, password: pass })
      .then(function(res) {
        var d = res.data.data || res.data;
        AuthService.setSession(d.token, d.role, d.email || user, d.displayName);
        ToastService.success('Welcome back, ' + (d.displayName || d.email) + '!');
        AuthService.redirectToHome();
      })
      .catch(function(err) {
        if (err.data && err.data.validationErrors) {
          var msgs = [];
          for (var k in err.data.validationErrors) {
            msgs.push(err.data.validationErrors[k]);
          }
          $scope.error = msgs.join(' | ');
        } else {
          $scope.error = (err.data && (err.data.message || err.data.error)) || 'Invalid email/roll number or password.';
        }
        ToastService.error($scope.error);
      })
      .finally(function() {
        $scope.loading = false;
      });
  };
}]);
