// auth.service.js
angular.module('pmpApp')
.service('AuthService', ['$location', function($location) {

  this.isLoggedIn = function() {
    return !!localStorage.getItem('pmp_token');
  };

  this.token = function() {
    return localStorage.getItem('pmp_token');
  };

  this.role = function() {
    return localStorage.getItem('pmp_role');
  };

  this.email = function() {
    return localStorage.getItem('pmp_email');
  };

  this.displayName = function() {
    return localStorage.getItem('pmp_name') || this.email();
  };

  this.setSession = function(token, role, email, name) {
    localStorage.setItem('pmp_token', token);
    localStorage.setItem('pmp_role', role);
    localStorage.setItem('pmp_email', email);
    if (name) localStorage.setItem('pmp_name', name);
  };

  this.logout = function() {
    localStorage.removeItem('pmp_token');
    localStorage.removeItem('pmp_role');
    localStorage.removeItem('pmp_email');
    localStorage.removeItem('pmp_name');
    $location.path('/login');
  };

  this.redirectToHome = function() {
    var role = this.role();
    if (role === 'STUDENT') $location.path('/student/dashboard');
    else if (role === 'COMPANY') $location.path('/company/dashboard');
    else if (role === 'ADMIN')   $location.path('/admin/dashboard');
    else $location.path('/login');
  };
}]);
