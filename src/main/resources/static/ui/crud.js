(function () {
    function showStatus(message, statusNode) {
        if (!statusNode) {
            window.alert(message);
            return;
        }

        statusNode.hidden = false;
        statusNode.textContent = message;
    }

    function clearStatus(statusNode) {
        if (!statusNode) {
            return;
        }

        statusNode.hidden = true;
        statusNode.textContent = "";
    }

    function setFormMode(form, data) {
        const idField = form.querySelector('input[name="id"]');
        idField.value = data.id || "";

        Array.from(form.elements).forEach((element) => {
            if (!element.name || element.name === "id") {
                return;
            }

            const value = data[element.name];
            if (value !== undefined) {
                element.value = value;
            }
        });
    }

    function serializeForm(form, omitFields) {
        const payload = {};
        const formData = new FormData(form);
        const omitSet = new Set(omitFields || []);

        formData.forEach((value, key) => {
            if (key === "id" || omitSet.has(key)) {
                return;
            }
            payload[key] = value;
        });

        return payload;
    }

    async function request(url, method, payload) {
        const response = await fetch(url, {
            method: method,
            headers: {
                "Content-Type": "application/json"
            },
            body: payload ? JSON.stringify(payload) : null
        });

        const contentType = response.headers.get("content-type") || "";
        const body = contentType.includes("application/json") ? await response.json() : null;

        if (!response.ok) {
            throw new Error(body && body.message ? body.message : "요청 처리 중 오류가 발생했습니다.");
        }

        return body;
    }

    document.addEventListener("DOMContentLoaded", function () {
        const form = document.querySelector(".js-crud-form");

        if (!form) {
            return;
        }

        const statusNode = document.querySelector(".js-status-message");
        const resetButton = document.querySelector(".js-reset-form");
        const apiBase = form.dataset.apiBase;

        form.addEventListener("submit", async function (event) {
            event.preventDefault();
            clearStatus(statusNode);

            const id = form.querySelector('input[name="id"]').value;
            const url = id ? apiBase + "/" + id : apiBase;
            const method = id ? "PUT" : "POST";
            const createOmit = (form.dataset.createOmit || "")
                .split(",")
                .map((item) => item.trim())
                .filter(Boolean);

            try {
                await request(url, method, serializeForm(form, id ? [] : createOmit));
                window.location.reload();
            } catch (error) {
                showStatus(error.message, statusNode);
            }
        });

        if (resetButton) {
            resetButton.addEventListener("click", function () {
                form.reset();
                form.querySelector('input[name="id"]').value = "";
                clearStatus(statusNode);
            });
        }

        document.querySelectorAll(".js-edit-item").forEach((button) => {
            button.addEventListener("click", function () {
                setFormMode(form, button.dataset);
                clearStatus(statusNode);
                window.scrollTo({ top: 0, behavior: "smooth" });
            });
        });

        document.querySelectorAll(".js-delete-item").forEach((button) => {
            button.addEventListener("click", async function () {
                clearStatus(statusNode);

                if (!window.confirm("정말 삭제하시겠습니까?")) {
                    return;
                }

                try {
                    await request(button.dataset.deleteUrl, "DELETE");
                    window.location.reload();
                } catch (error) {
                    showStatus(error.message, statusNode);
                }
            });
        });
    });
})();
