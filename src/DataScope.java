/**
 * 数据范围模型
 */
public class DataScope {
    private Long scopeId;
    private String scopeCode;
    private String scopeName;
    private String description;

    // 构造函数、getter、setter
    public DataScope() {}

    public DataScope(Long scopeId, String scopeCode, String scopeName, String description) {
        this.scopeId = scopeId;
        this.scopeCode = scopeCode;
        this.scopeName = scopeName;
        this.description = description;
    }

    // getter和setter方法
    public Long getScopeId() { return scopeId; }
    public void setScopeId(Long scopeId) { this.scopeId = scopeId; }

    public String getScopeCode() { return scopeCode; }
    public void setScopeCode(String scopeCode) { this.scopeCode = scopeCode; }

    public String getScopeName() { return scopeName; }
    public void setScopeName(String scopeName) { this.scopeName = scopeName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return scopeName;
    }
}

