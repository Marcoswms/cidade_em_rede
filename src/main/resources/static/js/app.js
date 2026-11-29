(function () {
    "use strict";

    // Marca no menu a página atual
    document.addEventListener("DOMContentLoaded", function () {
        document.querySelectorAll(".menu a").forEach(function (a) {
            if (a.pathname === location.pathname) {
                a.classList.add("ativo");
            }
        });
    });

})();