import { errorMessage } from '../api/api.js'

export function ErrorMessage({ error }) {
    if (!error) return null
    return <div className="alert alert-danger" role="alert">{errorMessage(error)}
        {error.code && <small className="d-block">{error.code}</small>}
        {error.fields && typeof error.fields === 'object' && <ul className="mb-0">{Object.entries(error.fields).map(([name, value]) => <li key={name}>{name}: {String(value)}</li>)}</ul>}
    </div>
}

export function FormFields({ fields, values, setValues, disabled = false, editing = false, references = {} }) {
    return <div className="form-grid">{fields.filter(f => !editing || !f.createOnly).map(f => {
        const props = {
            id: 'field-' + f.name, value: values[f.name] ?? '', disabled,
            onChange: event => setValues(previous => ({ ...previous, [f.name]: event.target.value })),
            required: Boolean(f.required), className: 'form-control'
        }
        return <div className={f.type === 'textarea' ? 'full-field' : ''} key={f.name}>
            <label className="form-label" htmlFor={props.id}>{f.label}{f.required && ' *'}</label>
            {f.type === 'id' && references[f.name] ? <select {...props} className="form-select">
                <option value="">{f.required ? '선택하세요' : '선택 안 함'}</option>
                {props.value && !references[f.name].some(option => option.id === props.value) && <option value={props.value}>{props.value} (현재 값)</option>}
                {references[f.name].map(option => <option key={option.id} value={option.id}>{option.label}</option>)}
            </select> : f.type === 'select' ? <select {...props} className="form-select">
                <option value="">{f.required ? '선택하세요' : '선택 안 함'}</option>
                {f.values.map(value => <option key={value} value={value}>{value}</option>)}
            </select> : f.type === 'textarea' ? <textarea {...props} rows={4} /> :
                <input {...props} type={f.type === 'id' || f.type === 'number' ? 'text' : f.type}
                    inputMode={f.type === 'id' || f.integer ? 'numeric' : f.type === 'number' ? 'decimal' : undefined}
                    step={f.type === 'datetime-local' ? '0.000001' : undefined} />}
        </div>
    })}</div>
}
