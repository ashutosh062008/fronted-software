// app.js
angular.module('pmpApp', ['ngRoute'])

.config(['$routeProvider', '$httpProvider', function($routeProvider, $httpProvider) {

  $routeProvider
    .when('/login',    { templateUrl: 'views/login.html', controller: 'LoginCtrl' })
    .when('/register', { templateUrl: 'views/register.html', controller: 'RegisterCtrl' })

    // Student Routes
    .when('/student/dashboard',    { templateUrl: 'views/student/dashboard.html',    controller: 'StudentDashCtrl' })
    .when('/student/drives',       { templateUrl: 'views/student/drives.html',       controller: 'StudentDrivesCtrl' })
    .when('/student/applications', { templateUrl: 'views/student/applications.html', controller: 'StudentAppsCtrl' })
    .when('/student/profile',      { templateUrl: 'views/student/profile.html',      controller: 'StudentProfileCtrl' })

    // Recruiter / Company Routes
    .when('/company/dashboard',    { templateUrl: 'views/company/dashboard.html',    controller: 'CompanyDashCtrl' })
    .when('/company/drives',       { templateUrl: 'views/company/drives.html',       controller: 'CompanyDrivesCtrl' })
    .when('/company/applications', { templateUrl: 'views/company/applications.html', controller: 'CompanyAppsCtrl' })

    // Admin / TPO Routes
    .when('/admin/dashboard',     { templateUrl: 'views/admin/dashboard.html',     controller: 'AdminDashCtrl' })
    .when('/admin/approvals',     { templateUrl: 'views/admin/approvals.html',     controller: 'AdminApprovalsCtrl' })
    .when('/admin/reports',       { templateUrl: 'views/admin/reports.html',       controller: 'AdminReportsCtrl' })
    .when('/admin/announcements', { templateUrl: 'views/admin/announcements.html', controller: 'AdminAnnouncementsCtrl' })

    .otherwise({ redirectTo: '/login' });

  // JWT Interceptor
  $httpProvider.interceptors.push(['$injector', function($injector) {
    return {
      request: function(config) {
        var token = localStorage.getItem('pmp_token');
        if (token) {
          config.headers['Authorization'] = 'Bearer ' + token;
        }
        return config;
      },
      responseError: function(rejection) {
        if (rejection.status === 401) {
          $injector.get('AuthService').logout();
          $injector.get('ToastService').error('Session expired. Please log in again.');
        }
        return Promise.reject(rejection);
      }
    };
  }]);
}])

// File input directive for AngularJS resume upload
.directive('fileModel', ['$parse', function($parse) {
  return {
    restrict: 'A',
    link: function(scope, element, attrs) {
      var model = $parse(attrs.fileModel);
      var modelSetter = model.assign;
      element.bind('change', function() {
        scope.$apply(function() {
          modelSetter(scope, element[0].files[0]);
        });
      });
    }
  };
}])

// Main Root Controller
.controller('MainCtrl', ['$scope', '$location', 'AuthService', 'ToastService', 'ApiService', '$interval',
function($scope, $location, AuthService, ToastService, ApiService, $interval) {
  $scope.authSvc = AuthService;
  $scope.toastSvc = ToastService;
  $scope.notifications = [];
  $scope.unreadCount = 0;
  $scope.showNotifications = false;

  $scope.currentPath = function() {
    return $location.path();
  };

  $scope.userInitial = function() {
    var name = AuthService.displayName() || AuthService.email() || 'U';
    return name.charAt(0).toUpperCase();
  };

  $scope.loadNotifications = function() {
    if (!AuthService.isLoggedIn()) return;
    ApiService.getNotifications().then(function(res) {
      $scope.notifications = res.data.data || [];
    }).catch(angular.noop);

    ApiService.getUnreadCount().then(function(res) {
      $scope.unreadCount = res.data.data || 0;
    }).catch(angular.noop);
  };

  $scope.toggleNotifications = function() {
    $scope.showNotifications = !$scope.showNotifications;
    if ($scope.showNotifications) {
      $scope.loadNotifications();
    }
  };

  $scope.markNotificationRead = function(n) {
    var nId = n.notificationId || n.id;
    if (!nId) return;
    ApiService.markNotificationRead(nId).then(function() {
      n.read = true;
      $scope.unreadCount = Math.max(0, $scope.unreadCount - 1);
    }).catch(angular.noop);
  };

  if (AuthService.isLoggedIn()) {
    $scope.loadNotifications();
  }

  // Poll notifications every 30 seconds
  var pollTimer = $interval(function() {
    if (AuthService.isLoggedIn()) {
      $scope.loadNotifications();
    }
  }, 30000);

  $scope.$on('$destroy', function() {
    if (pollTimer) $interval.cancel(pollTimer);
  });
}])

.run(['$rootScope', '$location', 'AuthService', function($rootScope, $location, AuthService) {
  $rootScope.$on('$routeChangeStart', function(event, next) {
    var path = $location.path();
    var publicRoutes = ['/login', '/register'];
    if (!AuthService.isLoggedIn() && publicRoutes.indexOf(path) === -1) {
      $location.path('/login');
    }
  });
}]);
